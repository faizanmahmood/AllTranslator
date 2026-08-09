package com.alltranslator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alltranslator.ui.components.GlassCard
import com.alltranslator.ui.components.GradientBrandText
import com.alltranslator.ui.components.LingoPreciseLogo
import com.alltranslator.ui.components.StitchDimens
import com.alltranslator.ui.components.StitchScreenContainer
import com.alltranslator.ui.theme.StitchColors
import com.alltranslator.ui.theme.StitchType

@Composable
fun AboutScreen(
    appVersion: String = "1.0.1",
    onRateApp: () -> Unit = {},
    onShareApp: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        StitchScreenContainer(
            safePaddingTop = true,
            safePaddingBottom = true,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    StitchColors.Primary.copy(alpha = 0.25f),
                                    StitchColors.Secondary.copy(alpha = 0.25f),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    LingoPreciseLogo(modifier = Modifier.size(96.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                GradientBrandText(text = "All Translator")
                Text(
                    "Version $appVersion",
                    style = StitchType.caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, StitchColors.BorderSubtle, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }

            GlassCard(modifier = Modifier.padding(top = 16.dp)) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    }
                    Column {
                        Text("Neural Translation Engine", style = StitchType.sectionTitle)
                        Text(
                            "Translate text, voice, and camera images across 100+ languages. " +
                                "Download offline packs for travel. Built with Kotlin Multiplatform.",
                            style = StitchType.bodySecondary,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StitchDimens.CardGap),
            ) {
                AboutActionCard(
                    label = "Rate App",
                    icon = Icons.Default.Star,
                    onClick = onRateApp,
                    modifier = Modifier.weight(1f),
                )
                AboutActionCard(
                    label = "Share App",
                    icon = Icons.Default.Share,
                    onClick = onShareApp,
                    modifier = Modifier.weight(1f),
                )
            }

            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Developer", style = StitchType.sectionTitle)
                    Text("KevinSol", style = StitchType.bodySecondary)
                    Text(
                        "Package: com.kevinsol.alltranslator",
                        style = StitchType.caption,
                        color = MaterialTheme.colorScheme.outline,
                    )
                    Text("Support: shanzaay19tariq@gmail.com", style = StitchType.caption)
                }
            }

            Text(
                "Features: text, chat, camera, offline packs, history, dictionary, auto/online/offline modes.",
                style = StitchType.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AboutActionCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, StitchColors.BorderSubtle, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        }
        Text(label, style = StitchType.listTitle)// Add comment for FF-03
    }
}
