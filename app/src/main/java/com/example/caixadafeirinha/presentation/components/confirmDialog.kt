package com.example.caixadafeirinha.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.caixadafeirinha.R
import com.example.caixadafeirinha.ui.theme.CaixaTheme
import com.example.caixadafeirinha.ui.theme.Red
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextOverflow

private val PurpleLight = Color(0xFFA66BFF)
private val PurpleDark = Color(0xFF7B3FE4)

private const val CAT_SIZE = 110
private const val CAT_OVERLAP = 56

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "Confirmar",
    dismissText: String = "Cancelar",
    destructive: Boolean = false
) {
    val floatY by rememberInfiniteTransition(label = "catFloat").animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "catFloatY"
    )

    val confirmBrush = if (destructive) {
        Brush.horizontalGradient(listOf(Red.copy(alpha = 0.85f), Red))
    } else {
        Brush.horizontalGradient(listOf(PurpleDark, PurpleLight))
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = CAT_SIZE.dp - CAT_OVERLAP.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // cartão
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = CAT_OVERLAP.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(PurpleLight.copy(alpha = 0.7f), PurpleLight.copy(alpha = 0.15f))
                            )
                        ),
                        RoundedCornerShape(28.dp)
                    )
                    .padding(horizontal = 24.dp)
                    .padding(top = (CAT_SIZE - CAT_OVERLAP + 12).dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PillButton(
                        text = dismissText,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        textColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.dp, PurpleLight.copy(alpha = 0.6f))
                    )
                    PillButton(
                        text = confirmText,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        textColor = Color.White,
                        brush = confirmBrush
                    )
                }
            }

            // brilho + gatinho
            Box(
                modifier = Modifier.size(CAT_SIZE.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(CAT_SIZE.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(PurpleLight.copy(alpha = 0.45f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )
                Image(
                    painter = painterResource(R.drawable.splash_icon),
                    contentDescription = null,
                    modifier = Modifier
                        .size(CAT_SIZE.dp)
                        .offset { IntOffset(0, floatY.dp.roundToPx()) }
                )
            }
        }
    }
}

@Composable
private fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color,
    brush: Brush? = null,
    border: BorderStroke? = null
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .then(if (brush != null) Modifier.background(brush) else Modifier)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 16.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF170830)
@Composable
private fun ConfirmDialogPreview() {
    CaixaTheme {
        ConfirmDialog(
            title = "Excluir produto?",
            message = "\"Chaveiro capivara\" será removido da lista. Essa ação não pode ser desfeita.",
            confirmText = "Excluir",
            destructive = true,
            onConfirm = {},
            onDismiss = {}
        )
    }
}