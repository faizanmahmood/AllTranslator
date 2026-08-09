package com.alltranslator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alltranslator.presentation.onboarding.OnboardingViewModel
import com.alltranslator.ui.components.GradientPrimaryButton
import com.alltranslator.ui.components.LingoPreciseLogo
import com.alltranslator.ui.theme.StitchColors
import com.alltranslator.ui.theme.StitchType
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val pages = listOf(
        Triple("Speak Every Language", "Break barriers with instant text and voice translation in over 100 languages.", Icons.Default.Translate),
        Triple("Camera & Offline", "Scan signs and documents, and download language packs for travel without Wi‑Fi.", Icons.Default.CameraAlt),
        Triple("You're Ready", "Pick languages, open the menu for offline packs, and start translating.", Icons.Default.Translate),
    )
    val (title, body, heroIcon) = pages[state.page]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .size(400.dp)
                .align(Alignment.TopEnd)
                .background(StitchColors.Primary.copy(alpha = 0.05f), CircleShape),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {
                    viewModel.complete()
                    onFinished()
                }) {
                    Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (state.page == 0) {
                    LingoPreciseLogo(
                        modifier = Modifier
                            .size(140.dp)
                            .padding(bottom = 32.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .padding(bottom = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .rotate(-6f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(heroIcon, contentDescription = null, modifier = Modifier.size(80.dp), tint = StitchColors.Primary)
                        }
                    }
                }
                Text(
                    title,
                    style = StitchType.screenTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    body,
                    modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp),
                    style = StitchType.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                repeat(pages.size) { index ->
                    Box(
                        modifier = Modifier
                            .then(
                                if (index == state.page) {
                                    Modifier.width(32.dp).height(8.dp)
                                } else {
                                    Modifier.size(8.dp)
                                },
                            )
                            .clip(CircleShape)
                            .background(
                                if (index == state.page) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                            ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            GradientPrimaryButton(
                text = if (state.page < pages.lastIndex) "Next" else "Get started",
                onClick = {
                    if (state.page < pages.lastIndex) {
                        viewModel.nextPage()
                    } else {
                        viewModel.complete()
                        onFinished()
                    }
                },
                leadingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            )
        }
    }
}
