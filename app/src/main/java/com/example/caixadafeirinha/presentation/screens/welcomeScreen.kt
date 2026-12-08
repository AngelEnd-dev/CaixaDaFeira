package com.example.caixadafeirinha.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caixadafeirinha.R

private val BgTop = Color(0xFF3A1670)
private val BgMiddle = Color(0xFF241046)
private val BgBottom = Color(0xFF170830)
private val PurpleLight = Color(0xFFA66BFF)
private val PurpleDark = Color(0xFF7B3FE4)
private val TitleSoft = Color(0xFFD9B8FF)

private data class Sparkle(val x: Float, val y: Float, val r: Float)

private val sparkles = listOf(
    Sparkle(0.12f, 0.10f, 14f),
    Sparkle(0.85f, 0.14f, 10f),
    Sparkle(0.07f, 0.38f, 8f),
    Sparkle(0.92f, 0.40f, 16f),
    Sparkle(0.20f, 0.78f, 10f),
    Sparkle(0.88f, 0.82f, 12f)
)

@Composable
fun WelcomeScreen(
    showNameField: Boolean = true,
    onStart: (feiraName: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val start = { onStart(name.ifBlank { "Minha feira" }) }

    val floatY by rememberInfiniteTransition(label = "float").animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "floatY"
    )

    Box(Modifier.fillMaxSize()) {
        WelcomeBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { it / 8 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.splash_icon),
                        contentDescription = null,
                        modifier = Modifier
                            .size(250.dp)
                            .offset { IntOffset(0, floatY.dp.roundToPx()) }
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Caixa da",
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Feirinha",
                        style = TextStyle(
                            brush = Brush.linearGradient(listOf(Color.White, TitleSoft)),
                            fontSize = 60.sp,
                            lineHeight = 62.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Seu controle de vendas, estoque\ne lucros em um só lugar ",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(36.dp))

                    if (showNameField) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = { Text("Nome da sua primeira feira") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { start() }),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedPlaceholderColor = Color.White.copy(alpha = 0.55f),
                                unfocusedPlaceholderColor = Color.White.copy(alpha = 0.55f),
                                focusedBorderColor = PurpleLight,
                                unfocusedBorderColor = PurpleLight.copy(alpha = 0.45f),
                                cursorColor = PurpleLight,
                                focusedContainerColor = Color.White.copy(alpha = 0.08f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.06f)
                            )
                        )

                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = { start() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .shadow(
                                    elevation = 18.dp,
                                    shape = RoundedCornerShape(50),
                                    ambientColor = PurpleLight,
                                    spotColor = PurpleLight
                                ),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(listOf(PurpleDark, PurpleLight))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Começar",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun WelcomeBackground() {
    val twinkle by rememberInfiniteTransition(label = "twinkle").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "twinkleAlpha"
    )

    Canvas(Modifier.fillMaxSize()) {
        // degradê base
        drawRect(Brush.verticalGradient(listOf(BgTop, BgMiddle, BgBottom)))

        // círculos suaves nos cantos
        drawCircle(
            color = PurpleDark.copy(alpha = 0.25f),
            radius = size.width * 0.6f,
            center = Offset(-size.width * 0.1f, size.height * 0.05f)
        )
        drawCircle(
            color = PurpleLight.copy(alpha = 0.15f),
            radius = size.width * 0.7f,
            center = Offset(size.width * 1.1f, size.height * 0.95f)
        )

        // brilho atrás do gato
        val glowCenter = Offset(size.width / 2f, size.height * 0.28f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PurpleLight.copy(alpha = 0.40f), Color.Transparent),
                center = glowCenter,
                radius = size.width * 0.7f
            ),
            radius = size.width * 0.7f,
            center = glowCenter
        )

        // estrelinhas
        sparkles.forEachIndexed { i, s ->
            val alpha = if (i % 2 == 0) twinkle else 1.35f - twinkle
            sparkle(
                center = Offset(size.width * s.x, size.height * s.y),
                r = s.r.dp.toPx(),
                color = Color.White.copy(alpha = alpha)
            )
        }
    }
}

private fun DrawScope.sparkle(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        quadraticBezierTo(center.x, center.y, center.x + r, center.y)
        quadraticBezierTo(center.x, center.y, center.x, center.y + r)
        quadraticBezierTo(center.x, center.y, center.x - r, center.y)
        quadraticBezierTo(center.x, center.y, center.x, center.y - r)
        close()
    }
    drawPath(path, color)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WelcomeScreenPreview() {
    WelcomeScreen(onStart = {})
}