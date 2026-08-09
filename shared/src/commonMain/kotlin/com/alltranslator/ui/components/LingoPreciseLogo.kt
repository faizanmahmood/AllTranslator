package com.alltranslator.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import alltranslator.shared.generated.resources.Res
import alltranslator.shared.generated.resources.lingoprecise_logo

@Composable
fun LingoPreciseLogo(
    modifier: Modifier = Modifier,
    contentDescription: String = "All Translator logo",
) {
    Image(
        painter = painterResource(Res.drawable.lingoprecise_logo),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}
