package com.alltranslator.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alltranslator.ui.components.GlassCard
import com.alltranslator.ui.components.StitchScreenContainer
import com.alltranslator.ui.components.StitchScreenTitle
import com.alltranslator.ui.theme.StitchType

@Composable
fun TermsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        StitchScreenContainer(
            safePaddingTop = true,
            safePaddingBottom = true,
        ) {
            StitchScreenTitle("Terms & conditions")
            GlassCard {
                Text(
                    text = TERMS_TEXT,
                    style = StitchType.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp),
                )
            }
        }
    }
}

private val TERMS_TEXT = """
Last updated: May 2026

1. Acceptance
By installing or using All Translator ("the App"), you agree to these Terms & Conditions. If you do not agree, do not use the App.

2. Service description
The App provides language translation, optical character recognition (camera/photo), dictionary lookup, and related tools. Translation quality depends on your device, network connection, and selected languages. Offline features require downloading language packs.

3. Internet and third-party services
Online translation and dictionary features may use third-party APIs. You are responsible for data charges from your mobile provider. We do not guarantee availability, accuracy, or fitness of translations for legal, medical, or official use.

4. Privacy
The App processes text and images on your device where possible. Network requests for online translation send only the text required to perform the service. Refer to our privacy practices on the Google Play listing.

5. Acceptable use
You may not use the App for unlawful purposes, to infringe others' rights, or to transmit harmful content. You are responsible for content you translate or share.

6. Intellectual property
The App, its design, and branding are owned by the developer. Third-party libraries and services retain their respective licenses.

7. Disclaimer
THE APP IS PROVIDED "AS IS" WITHOUT WARRANTIES OF ANY KIND. WE ARE NOT LIABLE FOR INDIRECT, INCIDENTAL, OR CONSEQUENTIAL DAMAGES ARISING FROM USE OF THE APP, INCLUDING RELIANCE ON TRANSLATIONS.

8. Changes
We may update these terms or the App. Continued use after changes constitutes acceptance.

9. Contact
Questions: shanzaay19tariq@gmail.com
KevinSol
""".trimIndent()
