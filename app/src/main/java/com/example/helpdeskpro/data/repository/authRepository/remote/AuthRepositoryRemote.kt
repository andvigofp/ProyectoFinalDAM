package com.example.helpdeskpro.data.repository.authRepository.remote

import com.example.helpdeskpro.data.remote.HelpdeskApi
import com.example.helpdeskpro.data.remote.ApiException
import com.example.helpdeskpro.data.remote.LoginRequest
import com.example.helpdeskpro.data.remote.PasswordRecoveryRequest
import com.example.helpdeskpro.data.remote.RegisterRequest
import com.example.helpdeskpro.data.remote.ResetPasswordRequest
import com.example.helpdeskpro.data.remote.SessionTokenStore
import com.example.helpdeskpro.data.remote.apiCall
import com.example.helpdeskpro.data.remote.catalogKey
import com.example.helpdeskpro.data.remote.toRoleCode
import com.example.helpdeskpro.modelo.CrearCuentaDTO
import com.example.helpdeskpro.modelo.LoginDTO
import com.example.helpdeskpro.modelo.RecuperarContrasenaDTO
import com.example.helpdeskpro.modelo.RestablecerContrasenaDTO
import com.example.helpdeskpro.modelo.SesionUsuarioDTO
import retrofit2.HttpException

class AuthRepositoryRemote(
    private val api: HelpdeskApi,
    private val tokenStore: SessionTokenStore
) : com.example.helpdeskpro.data.repository.authRepository.AuthRepository {
    /**
     * Autentica al usuario y guarda el token de sesión recibido.
     *
     * @param credenciales correo y contraseña proporcionados.
     * @return sesión del usuario autenticado.
     */
    override suspend fun iniciarSesion(credenciales: LoginDTO): SesionUsuarioDTO =
        apiCall {
            val response = api.login(LoginRequest(credenciales.email, credenciales.password))
            if (!response.isSuccessful) {
                throw HttpException(response)
            }
            val tokenResponse = response.body() ?: throw IllegalStateException()
            val apiBaseUrl = response.raw().request().url().newBuilder()
                .encodedPath("/")
                .query(null)
                .fragment(null)
                .build()
                .toString()
            tokenStore.save(tokenResponse.token, apiBaseUrl)
            SesionUsuarioDTO(
                userId = tokenResponse.usuario.id.toString(),
                rol = tokenResponse.usuario.rolNombre.toRoleCode(),
                nombre = tokenResponse.usuario.nombre
            )
        }

    /**
     * Registra una cuenta en el servidor usando el departamento seleccionado.
     *
     * @param datos datos personales y credenciales de la nueva cuenta.
     * @return sesión asociada a la cuenta registrada.
     */
    override suspend fun crearCuenta(datos: CrearCuentaDTO): SesionUsuarioDTO = apiCall {
        val departmentId = api.catalog("departamentos")
            .firstOrNull { it.nombre.catalogKey() == datos.departamento.catalogKey() }
            ?.id
            ?: throw ApiException("El departamento seleccionado ya no existe en el servidor.")
        val response = api.register(
            RegisterRequest(
                nombre = datos.nombre,
                apellidos = datos.apellidos,
                email = datos.email,
                password = datos.password,
                telefono = datos.telefono,
                departamentoId = departmentId
            )
        )
        SesionUsuarioDTO(
            userId = response.id.toString(),
            rol = response.rolNombre.toRoleCode(),
            nombre = datos.nombre
        )
    }

    /**
     * Solicita al servidor el envío del código de recuperación.
     *
     * @param solicitud correo de la cuenta que solicita recuperar la contraseña.
     */
    override suspend fun recuperarContrasena(solicitud: RecuperarContrasenaDTO) {
        apiCall {
            api.requestPasswordRecovery(PasswordRecoveryRequest(solicitud.email))
        }
    }

    /**
     * Envía al servidor el código de recuperación y la nueva contraseña.
     *
     * @param solicitud correo, código de verificación y nueva contraseña.
     */
    override suspend fun restablecerContrasena(solicitud: RestablecerContrasenaDTO) {
        apiCall {
            api.resetPassword(
                ResetPasswordRequest(
                    email = solicitud.email,
                    codigo = solicitud.codigo,
                    nuevaContrasena = solicitud.nuevaContrasena
                )
            )
        }
    }
}
