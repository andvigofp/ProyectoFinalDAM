package com.example.helpdeskpro.vista.componentes.detalleIncidenciaTecnicoAdminComponente

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.helpdeskpro.R
import com.example.helpdeskpro.modelo.ComentarioIncidenciaDTO
import com.example.helpdeskpro.modelo.HistorialIncidenciaDTO
import com.example.helpdeskpro.ui.theme.HelpdeskProTheme


/**
 * Muestra los comentarios y el historial de la incidencia para técnico y administrador.
 *
 * @param comentarios comentarios asociados a la incidencia.
 * @param historial movimientos registrados de la incidencia.
 * @param modifier modificador aplicado al texto.
 */
@Composable
fun ComentariosHistorialComponent(
    comentarios: List<ComentarioIncidenciaDTO>,
    historial: List<HistorialIncidenciaDTO>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.employee_comments),
                style = MaterialTheme.typography.titleSmall
            )
            if (comentarios.isEmpty()) {
                Text(
                    text = stringResource(R.string.employee_no_comments),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                comentarios.forEach { comentario ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = comentario.autor,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = comentario.texto,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.employee_history),
                style = MaterialTheme.typography.titleSmall
            )
            if (historial.isEmpty()) {
                Text(
                    text = stringResource(R.string.employee_no_history),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                historial.forEach { movimiento ->
                    Text(
                        text = stringResource(
                            R.string.employee_history_entry,
                            movimiento.fecha,
                            movimiento.descripcion
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
/** Previsualiza la sección de comentarios e historial. */
private fun ComentariosHistorialComponentPreview() {
    HelpdeskProTheme(dynamicColor = false) {
        ComentariosHistorialComponent(
            comentarios = listOf(
                ComentarioIncidenciaDTO(
                    autor = "Marta Ruiz",
                    texto = "El correo sigue bloqueado"
                )
            ),
            historial = listOf(
                HistorialIncidenciaDTO(
                    fecha = "16/11/2026",
                    descripcion = "Estado actualizado a EN PROCESO"
                ),
                HistorialIncidenciaDTO(
                    fecha = "16/11/2026",
                    descripcion = "Solución aplicada: Se desbloqueó la cuenta"
                )
            )
        )
    }
}
