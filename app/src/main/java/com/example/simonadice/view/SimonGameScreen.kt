package com.example.simonadice.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simonadice.model.GameConfig
import com.example.simonadice.model.GameState
import com.example.simonadice.model.KawaiiColor
import com.example.simonadice.viewmodel.SimonViewModel

@Composable
fun SimonGameScreen(viewModel: SimonViewModel) {
    val gameState by viewModel.gameState.collectAsState()
    val level by viewModel.level.collectAsState()
    val litButtonId by viewModel.litButtonId.collectAsState()
    val message by viewModel.message.collectAsState()
    val currentRecord by viewModel.currentRecord.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF0F5))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "RONDA: $level",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF06292)
                )

                Text(
                    text = message,
                    fontSize = 16.sp,
                    color = Color.Gray
                )

                if (currentRecord.highScore > 0) {
                    Text(
                        text = "RECORD: ${currentRecord.highScore} (${currentRecord.playerName})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBA68C8),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        Column {
            Row {
                SimonButton(GameConfig.COLORS[0], litButtonId == 0, gameState) { viewModel.handlePlayerInput(0) }
                SimonButton(GameConfig.COLORS[1], litButtonId == 1, gameState) { viewModel.handlePlayerInput(1) }
            }
            Row {
                SimonButton(GameConfig.COLORS[2], litButtonId == 2, gameState) { viewModel.handlePlayerInput(2) }
                SimonButton(GameConfig.COLORS[3], litButtonId == 3, gameState) { viewModel.handlePlayerInput(3) }
            }
        }

        Button(
            onClick = { viewModel.startGame() },
            enabled = gameState != GameState.SIMON,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF06292)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .height(56.dp)
                .fillMaxWidth(0.6f)
        ) {
            Text(
                text = if (gameState == GameState.GAMEOVER) "REINTENTAR" else "START",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SimonButton(
    colorData: KawaiiColor,
    isLit: Boolean,
    gameState: GameState,
    onClick: () -> Unit
) {
    val targetColor = if (isLit) Color(android.graphics.Color.parseColor(colorData.activeHex))
    else Color(android.graphics.Color.parseColor(colorData.colorHex))

    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(200),
        label = ""
    )

    val scale = if (isLit) 0.95f else 1f

    Box(
        modifier = Modifier
            .size(140.dp)
            .padding(8.dp)
            .scale(scale)
            .shadow(8.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(animatedColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = gameState == GameState.PLAYER,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(text = colorData.label, fontSize = 40.sp)
    }
}