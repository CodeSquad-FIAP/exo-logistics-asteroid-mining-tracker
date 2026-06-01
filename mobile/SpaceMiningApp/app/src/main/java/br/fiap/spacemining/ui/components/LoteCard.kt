package br.fiap.spacemining.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        StatusLote.EM_TRANSITO -> statusTransito
        StatusLote.CRITICO -> statusCritico
    }
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = primaryDark),
        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(lote.nomeMineral, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.2f)) {
                    Text(lote.status.name.replace("_", " "),
                         modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                         color = statusColor, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Missão: ${lote.missao}", color = Color.LightGray, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("${lote.pesoKg} kg • $${lote.precoPorKg}/kg", color = Color.Gray, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("$${String.format("%,.2f", lote.precoTotal)} USD", color = goldAccent,
                     fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Button(onClick = onClick,
                       colors = ButtonDefaults.buttonColors(containerColor = accentBlue),
                       shape = RoundedCornerShape(8.dp)) { Text("Ver Detalhes") }
            }
        }
    }
}
