package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.content.CopyDeck
import com.example.core.AchievementDef
import com.example.core.Achievements
import com.example.feedback.SteppyFeedback
import com.example.ui.components.CapybaraCompanion
import com.example.ui.components.GoalProgressBar
import com.example.ui.theme.SteppyColors
import com.example.viewmodel.MainUiState
import com.example.viewmodel.SharePayload
import kotlinx.coroutines.launch

@Composable
fun AchievementsScreen(
    state: MainUiState,
    onShareAchievement: (SharePayload) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val lang = state.profile.language
    val s = CopyDeck.strings(lang)
    val unlockedMap = state.unlockedAchievements
    val progress = unlockedMap.size.toFloat() / Achievements.ALL.size.coerceAtLeast(1).toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SteppyColors.Cream),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .testTag("achievements_grid")
        ) {
            item(span = { GridItemSpan(2) }) {
                Column {
                    Text(
                        text = s.achTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SteppyColors.Ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = CopyDeck.format(
                            s.achSubtitle,
                            mapOf(
                                "count" to unlockedMap.size.toString(),
                                "total" to Achievements.ALL.size.toString()
                            )
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SteppyColors.Muted
                    )
                    Spacer(Modifier.height(8.dp))
                    GoalProgressBar(
                        progress = progress,
                        height = 8.dp,
                        fillColor = SteppyColors.Gold,
                        modifier = Modifier.testTag("achievements_progress_bar")
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = s.achTapToShare,
                        style = MaterialTheme.typography.labelSmall,
                        color = SteppyColors.Gold
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }

            items(Achievements.ALL, key = { it.key }) { def ->
                val isUnlocked = def.key in unlockedMap
                AchievementCard(
                    def = def,
                    lang = lang,
                    isUnlocked = isUnlocked,
                    onClick = {
                        if (isUnlocked) {
                            onShareAchievement(
                                SharePayload(
                                    steps = state.lifetimeSteps.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                                    headlineOverride = "${state.profile.petName} · ${def.title(lang)}",
                                    pose = def.pose
                                )
                            )
                        } else {
                            SteppyFeedback.playSoftPop(context)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    CopyDeck.format(
                                        s.achLockedSnackbar,
                                        mapOf(
                                            "title" to def.title(lang),
                                            "hint" to def.hint(lang)
                                        )
                                    )
                                )
                            }
                        }
                    }
                )
            }

            item(span = { GridItemSpan(2) }) {
                Spacer(Modifier.height(16.dp))
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun AchievementCard(
    def: AchievementDef,
    lang: com.example.core.AppLanguage,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isUnlocked) 1f else 0.65f)
            .testTag("achievement_card_${def.key}"),
        shape = RoundedCornerShape(22.dp),
        color = if (isUnlocked) SteppyColors.CardWhite else SteppyColors.CreamSurface,
        border = BorderStroke(
            width = if (isUnlocked) 1.5.dp else 1.dp,
            color = if (isUnlocked) SteppyColors.Gold else SteppyColors.CreamDeep
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isUnlocked) {
                CapybaraCompanion(
                    pose = def.pose,
                    contentDescription = def.title(lang),
                    size = 76.dp
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SteppyColors.CreamDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = def.hint(lang),
                        tint = SteppyColors.Muted,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = def.title(lang),
                style = MaterialTheme.typography.titleMedium,
                color = SteppyColors.Ink,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = def.hint(lang),
                style = MaterialTheme.typography.labelSmall,
                color = SteppyColors.Muted,
                textAlign = TextAlign.Center
            )
        }
    }
}
