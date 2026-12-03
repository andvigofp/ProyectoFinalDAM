package com.example.helpdeskpro.data.remote

import android.content.Context
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.helpdeskpro.BuildConfig
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.HttpUrl
import okhttp3.OkHttpClient

private val Context.sessionDataStore by preferencesDataStore(
    name = "helpdesk_session",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "helpdesk_session"))
    }
)

/**
 * Almacena el token de sesión cifrado en DataStore.
 *
 * @param context contexto usado para acceder al almacén de preferencias.
 */
class SessionTokenStore(context: Context) {
    private val dataStore = context.applicationContext.sessionDataStore
    private val tokenKey = stringPreferencesKey(TOKEN_KEY)
    private val apiBaseUrlKey = stringPreferencesKey(API_BASE_URL_KEY)
    private val cipher = AndroidKeystoreTokenCipher()

    /**
     * Lee el token de sesión y cifra los valores heredados que aún estén sin cifrar.
     *
     * @return token descifrado, o null si no hay ninguno almacenado.
     */
    fun get(): String? = runBlocking {
        val storedToken = dataStore.data.first()[tokenKey] ?: return@runBlocking null
        if (storedToken.startsWith(ENCRYPTED_TOKEN_PREFIX)) {
            cipher.decrypt(storedToken)
        } else {
            val encryptedToken = cipher.encrypt(storedToken)
            dataStore.edit { preferences ->
                if (preferences[tokenKey] == storedToken) {
                    preferences[tokenKey] = encryptedToken
                }
            }
            storedToken
        }
    }

    /**
     * Cifra y guarda el token de sesión.
     *
     * @param token token que se va a almacenar.
     * @param apiBaseUrl origen del servidor que emitió el token.
     */
    suspend fun save(token: String, apiBaseUrl: String? = null) {
        val encryptedToken = cipher.encrypt(token)
        dataStore.edit { preferences ->
            preferences[tokenKey] = encryptedToken
            if (apiBaseUrl.isNullOrBlank()) {
                preferences.remove(apiBaseUrlKey)
            } else {
                preferences[apiBaseUrlKey] = apiBaseUrl
            }
        }
    }

    /**
     * Devuelve el origen de API que emitió el token de sesión actual.
     *
     * @return URL base del servidor autenticado, o null si aún no hay origen asociado.
     */
    fun getApiBaseUrl(): String? = runBlocking {
        dataStore.data.first()[apiBaseUrlKey]
    }

    /**
     * Asocia el primer servidor que responde a una sesión antigua sin origen guardado.
     *
     * @param apiBaseUrl origen del servidor que respondió a la petición autenticada.
     */
    fun pinApiBaseUrlIfMissing(apiBaseUrl: String) {
        runBlocking {
            dataStore.edit { preferences ->
                if (preferences[tokenKey] != null && preferences[apiBaseUrlKey] == null) {
                    preferences[apiBaseUrlKey] = apiBaseUrl
                }
            }
        }
    }

    /**
     * Elimina el token de sesión y el origen de API asociado.
     */
    suspend fun clear() {
        dataStore.edit { preferences ->
            preferences.remove(tokenKey)
            preferences.remove(apiBaseUrlKey)
        }
    }

    private companion object {
        const val TOKEN_KEY = "jwt"
        const val API_BASE_URL_KEY = "api_base_url"
        const val ENCRYPTED_TOKEN_PREFIX = "enc:v1:"
    }
}

/**
 * Configura Retrofit y OkHttp para acceder a la API de Helpdesk Pro.
 *
 * @param context contexto de la aplicación usado para la sesión.
 */
class HelpdeskApiClient(context: Context) {
    val tokenStore = SessionTokenStore(context)
    val api: HelpdeskApi = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(
            OkHttpClient.Builder()
                // Respaldo automático: si la URL principal no responde
                // (error de red, no de la API), reintenta contra la URL
                // de fallback (la nube). Así la misma app funciona en local
                // con Docker y sin él contra Railway.
                // - La URL principal solo espera unos segundos a conectar
                //   (por defecto OkHttp espera 10 s).
                // - Si la principal falla, durante un rato todas las peticiones
                //   van directas al respaldo, sin volver a esperar cada vez.
                .addInterceptor { chain ->
                    val request = chain.request()
                    val sessionBaseUrl = tokenStore.getApiBaseUrl()
                    val isLoginRequest =
                        request.url().encodedPath() == "/api/auth/login"
                    val response = if (sessionBaseUrl != null &&
                        !isLoginRequest &&
                        BuildConfig.API_FALLBACK_URL.isNotBlank()
                    ) {
                        val sessionBase = HttpUrl.parse(sessionBaseUrl)
                            ?: throw IllegalStateException(
                                "La URL del servidor de la sesión no es válida."
                            )
                        val sessionRequest = request.newBuilder()
                            .url(
                                request.url().newBuilder()
                                    .scheme(sessionBase.scheme())
                                    .host(sessionBase.host())
                                    .port(sessionBase.port())
                                    .build()
                            )
                            .build()
                        chain.proceed(sessionRequest)
                    } else {
                        val fallback = BuildConfig.API_FALLBACK_URL
                            .takeIf { it.isNotBlank() }
                            ?.let(HttpUrl::parse)
                        if (fallback == null || request.url().host() == fallback.host()) {
                            chain.proceed(request)
                        } else {
                            val retryRequest = request.newBuilder()
                                .url(
                                    request.url().newBuilder()
                                        .scheme(fallback.scheme())
                                        .host(fallback.host())
                                        .port(fallback.port())
                                        .build()
                                )
                                .build()
                            if (System.currentTimeMillis() < usarRespaldoHasta) {
                                chain.proceed(retryRequest)
                            } else {
                                try {
                                    chain.withConnectTimeout(
                                        ESPERA_PRINCIPAL_SEGUNDOS,
                                        TimeUnit.SECONDS
                                    ).proceed(request)
                                } catch (_: IOException) {
                                    usarRespaldoHasta =
                                        System.currentTimeMillis() + DURACION_RESPALDO_MS
                                    chain.proceed(retryRequest)
                                }
                            }
                        }
                    }
                    val responseUrl = response.request().url()
                    val apiBaseUrl = responseUrl.newBuilder()
                        .encodedPath("/")
                        .query(null)
                        .fragment(null)
                        .build()
                        .toString()
                    tokenStore.pinApiBaseUrlIfMissing(apiBaseUrl)
                    response
                }
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder().apply {
                        tokenStore.get()?.let { header("Authorization", "Bearer $it") }
                    }.build()
                    chain.proceed(request)
                }
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(HelpdeskApi::class.java)

    private companion object {
        /** Segundos que se espera a conectar con la URL principal (Docker local). */
        const val ESPERA_PRINCIPAL_SEGUNDOS = 2

        /** Tiempo que se usa directamente el respaldo tras un fallo de la principal. */
        const val DURACION_RESPALDO_MS = 60_000L

        /** Hasta cuándo (en ms) las peticiones van directas a la URL de respaldo. */
        @Volatile
        var usarRespaldoHasta = 0L
    }
}

class ApiException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Ejecuta una llamada a la API y convierte los errores de red o HTTP en [ApiException].
 *
 * @param T tipo del valor producido por la llamada.
 * @param block operación suspendida que se ejecuta.
 * @return resultado de la operación si se completa correctamente.
 * @throws ApiException si la API devuelve un error HTTP o no es posible conectar.
 */
suspend fun <T> apiCall(block: suspend () -> T): T = try {
    block()
} catch (exception: CancellationException) {
    throw exception
} catch (exception: HttpException) {
    val response = exception.response()?.errorBody()?.string()
    val parsed = response?.let {
        runCatching { Gson().fromJson(it, ErrorResponse::class.java) }.getOrNull()
    }
    throw ApiException(
        parsed?.mensaje?.takeIf(String::isNotBlank)
            ?: parsed?.error?.takeIf(String::isNotBlank)
            ?: "La API respondió con el código ${exception.code()}.",
        exception
    )
} catch (exception: IOException) {
    throw ApiException(
        "No se pudo conectar con la API. Comprueba que Spring Boot está iniciado y que la URL es correcta.",
        exception
    )
}
