package com.example.helpdeskpro.vista.componentes.recuperarContrasenaComponente

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.helpdeskpro.R
import com.example.helpdeskpro.ui.theme.HelpdeskProTheme

/**
 * Muestra una acción para regresar al inicio de sesión.
 *
 * @param onClick acción ejecutada al pulsar el botón.
 * @param enabled indica si el botón está habilitado.
 */
@Composable
fun BotonVolverLoginRecuperacionComponent(
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(stringResource(R.string.back_to_login))
    }
}

@Preview(showBackground = true)
@Composable
/** Previsualiza el botón para volver al inicio de sesión. */
private fun BotonVolverLoginRecuperacionComponentPreview() {
    HelpdeskProTheme(dynamicColor = false) {
        BotonVolverLoginRecuperacionComponent(onClick = {})
    }
}
