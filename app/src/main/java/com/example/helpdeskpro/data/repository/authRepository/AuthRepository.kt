package com.example.helpdeskpro.data.repository.authRepository

import com.example.helpdeskpro.modelo.CrearCuentaDTO
import com.example.helpdeskpro.modelo.LoginDTO
import com.example.helpdeskpro.modelo.RecuperarContrasenaDTO
import com.example.helpdeskpro.modelo.RestablecerContrasenaDTO
import com.example.helpdeskpro.modelo.SesionUsuarioDTO

interface AuthRepository {
    /**
     * Autentica al usuario con sus credenciales.
     *
     * @param credenciales correo y contraseña de acceso.
     * @return identidad y rol del usuario autenticado.
     */
    suspend fun iniciarSesion(credenciales: LoginDTO): SesionUsuarioDTO

    /**
     * Registra una cuenta nueva.
     *
     * @param datos información necesaria para crear la cuenta.
     * @return identidad y rol de la cuenta creada.
     */
    suspend fun crearCuenta(datos: CrearCuentaDTO): SesionUsuarioDTO

    /**
     * Solicita el proceso de recuperación de contraseña.
     *
     * @param solicitud correo de la cuenta que solicita recuperar la contraseña.
     */
    suspend fun recuperarContrasena(solicitud: RecuperarContrasenaDTO)

    /**
     * Restablece la contraseña usando el código recibido.
     *
     * @param solicitud correo, código de verificación y nueva contraseña.
     */
    suspend fun restablecerContrasena(solicitud: RestablecerContrasenaDTO)
}
