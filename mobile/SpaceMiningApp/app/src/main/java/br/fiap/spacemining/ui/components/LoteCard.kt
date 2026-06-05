package br.fiap.spacemining.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.fiap.spacemining.data.Lote
import br.fiap.spacemining.data.StatusLote
import br.fiap.spacemining.ui.theme.*

@Composable
fun LoteCard(lote: Lote, onClick: () -> Unit) {
    val statusColor = when (lote.status) {
        StatusLote.DISPONIVEL -> statusDisponivel
        StatusLote.EM_LEILAO -> accentPurple
        StatusLote.EM_TRANSITO -> statusTransito
        StatusLote.CRITICO -> statusCritico
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardDark),
        border = BorderStroke(1.dp, glassBorder)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {

                Text(lote.nomeMineral, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    color = textPrimary, letterSpacing = 1.sp)

                Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.15f)) {
                    Text(lote.status.name.replace("_", " "),
                         modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                         color = statusColor, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                         letterSpacing = 1.sp)
                }
            }

            Spacer(Modifier.height(6.dp))
            Text("Missão: ${lote.missao}", color = textSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Text("${lote.pesoKg} kg  •  $${lote.precoPorKg}/kg", color = textSecondary.copy(alpha = 0.7f), fontSize = 12.sp)

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = glassBorder, thickness = 0.5.dp)
            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {

                Text("$${String.format("%,.2f", lote.precoTotal)} USD", color = goldAccent,
                     fontWeight = FontWeight.Bold, fontSize = 18.sp)

                Button(onClick = onClick,
                       colors = ButtonDefaults.buttonColors(containerColor = accentBlue),
                       shape = RoundedCornerShape(10.dp),
                       contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
                    Text("DETALHES", fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}
