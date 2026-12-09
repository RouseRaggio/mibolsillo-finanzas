package co.edu.iub.mibolsillo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Círculo de color de una categoría, con una letra opcional adentro
@Composable
fun CirculoColor(hex: String, tamano: Dp = 40.dp, letra: String = "") {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(colorDesdeHex(hex))
    ) {
        if (letra.isNotEmpty()) {
            Text(
                text = letra,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (tamano.value * 0.4f).sp
            )
        }
    }
}
