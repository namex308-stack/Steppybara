package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.content.CopyDeck
import com.example.core.AppLanguage
import com.example.data.SteppyDatabase
import com.example.data.SteppyRepository
import com.example.ui.components.PillButton
import com.example.ui.components.SoftCard
import com.example.ui.theme.SteppyColors
import com.example.ui.theme.SteppybaraTheme
import java.util.Locale

class PrivacyRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = SteppyRepository(SteppyDatabase.getInstance(applicationContext).steppyDao())
        setContent {
            var lang by remember { mutableStateOf(AppLanguage.fromCode(Locale.getDefault().language)) }
            LaunchedEffect(Unit) {
                repo.getProfile()?.language?.let { lang = it }
            }
            SteppybaraTheme(language = lang) {
                val s = CopyDeck.strings(lang)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SteppyColors.Cream)
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 520.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = SteppyColors.Green,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = s.privacyRationaleTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SteppyColors.Ink,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        SoftCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = s.privacyRationaleBody,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SteppyColors.Ink,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        SoftCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SteppyColors.CreamSurface
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = s.disclaimerTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SteppyColors.Ink
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = s.disclaimerBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SteppyColors.Muted
                                )
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        PillButton(
                            text = s.doneBtn,
                            onClick = { finish() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
