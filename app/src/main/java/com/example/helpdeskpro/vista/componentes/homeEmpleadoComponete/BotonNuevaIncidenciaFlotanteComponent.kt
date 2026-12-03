package com.example.helpdeskpro.vista.componentes.homeEmpleadoComponete

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.helpdeskpro.ui.theme.HelpdeskProTheme

/**
 * Muestra un botón flotante para iniciar la creación de una incidencia.
 *
 * @param onClick acción ejecutada al pulsar el botón.
 * @param modifier modificador aplicado al botón.
 */
@Composable
fun BotonNuevaIncidenciaFlotanteComponent(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Text(
            text = "+",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
/** Previsualiza el botón flotante para crear una incidencia. */
private fun BotonNuevaIncidenciaFlotanteComponentPreview() {
    HelpdeskProTheme(dynamicColor = false) {
        BotonNuevaIncidenciaFlotanteComponent(onClick = {})
    }
}
