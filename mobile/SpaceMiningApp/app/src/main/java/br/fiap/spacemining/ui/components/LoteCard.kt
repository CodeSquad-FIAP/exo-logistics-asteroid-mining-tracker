package br.fiap.spacemining.ui.components

import androidx.compose.foundation.clickable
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
        StatusLote.DISPONIVEL -> stGreen
        StatusLote.EM_LEILAO -> cosmicViolet
        StatusLote.EM_TRANSITO -> stYellow
        StatusLote.CRITICO -> stRed
    }
    val statusLabel = when (lote.status) {
        StatusLote.DISPONIVEL -> "DISPONIVEL"
        StatusLote.EM_LEILAO -> "EM LEILAO"
        StatusLote.EM_TRANSITO -> "EM TRANSITO"
        StatusLote.CRITICO -> "CRITICO"
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp).clickable { onClick() },
        borderColor = glassBorderAccent,
        gradient = listOf(spaceCard, spaceCardLight)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top) {

            Column(Modifier.weight(1f)) {
                Text(lote.nomeMineral, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                    color = textPrimary, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(2.dp))
                Text(lote.missao, fontSize = 12.sp, color = textSecondary)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(4.dp),
                        color = statusColor.copy(alpha = 0.12f)) {
                        Text(statusLabel, fontSize = 9.sp, fontWeight = FontWeight.SemiBold,
                            color = statusColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("$ " + "%,.2f".format(lote.precoTotal), fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = cosmicCyan, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(2.dp))
                Text("USD", fontSize = 10.sp, color = textTertiary, letterSpacing = 1.5.sp)
            }
        }
    }
}
