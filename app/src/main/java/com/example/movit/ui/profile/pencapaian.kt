package com.example.movit.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.movit.R
import com.example.movit.ui.theme.MovitStrings
import com.example.movit.ui.theme.MovitTheme
import com.example.movit.ui.theme.StreakOrange

data class StreakDay(
    val label: String,
    val isDone: Boolean,
)

data class BadgeItem(
    val id: String,
    val title: String,
    val progressText: String = "",
    val isUnlocked: Boolean,
)

data class AchievementsData(
    val streakDays: Int = 6,
    val longestStreakDays: Int = 9,
    val weekDays: List<StreakDay> = listOf(
        StreakDay("Sen", true),
        StreakDay("Sel", true),
        StreakDay("Rab", true),
        StreakDay("Kam", true),
        StreakDay("Jum", true),
        StreakDay("Sab", true),
        StreakDay("Min", false),
    ),
    val badges: List<BadgeItem> = listOf(
        BadgeItem("1", "Langkah\nPertama", isUnlocked = true),
        BadgeItem("2", "Squat 100", isUnlocked = true),
        BadgeItem("3", "Streak 7 Hari", "6 / 7 hari", isUnlocked = false),
        BadgeItem("4", "Postur\nSempurna", "Skor 95% sekali", isUnlocked = false),
        BadgeItem("5", "Plank 60\nDetik", "Terbaik: 35 dtk", isUnlocked = false),
        BadgeItem("6", "Program\nSelesai", "2 / 12 hari", isUnlocked = false),
    ),
)

@Composable
fun AchievementsScreen(
    data: AchievementsData,
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MovitTheme.colors
    val earnedCount = data.badges.count { it.isUnlocked }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // --- 1. HEADER (< Pencapaian) ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                onClick = onBackClick,
                shape = MaterialTheme.shapes.small,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = MovitStrings.Common.back,
                        tint = colors.text,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(180f),
                    )
                }
            }

            Text(
                text = MovitStrings.Achievements.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.text,
            )
        }

        // --- 2. KARTU STREAK ORANYE ---
        StreakCard(
            streakDays = data.streakDays,
            longestStreakDays = data.longestStreakDays,
            weekDays = data.weekDays,
        )

        // --- 3. HEADER BAGIAN BADGE ("Badge" | "2 dari 6") ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = MovitStrings.Achievements.badge,
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
            )
            Text(
                text = MovitStrings.Achievements.badgeCount(earnedCount, data.badges.size),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }

        // --- 4. GRID 6 KARTU BADGE (2 baris x 3 kolom) ---
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            data.badges.chunked(3).forEach { rowBadges ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowBadges.forEach { badge ->
                        BadgeCard(
                            badge = badge,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // Jaga lebar kolom tetap 1/3 jika baris terakhir < 3 badge
                    repeat(3 - rowBadges.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakCard(
    streakDays: Int,
    longestStreakDays: Int,
    weekDays: List<StreakDay>,
) {
    val colors = MovitTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.orangeSoft,
        border = BorderStroke(1.dp, colors.orangeBorder),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Baris atas: Maskot + Info streak
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.movit_streak),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp),
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = MovitStrings.Achievements.streakDays(streakDays),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.orange,
                    )
                    Text(
                        text = MovitStrings.Achievements.streakRunning,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.text,
                    )
                    Text(
                        text = MovitStrings.Achievements.streakRecord(longestStreakDays),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                }
            }

            // Baris bawah: 7 lingkaran hari (Sen–Min)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                weekDays.forEach { day ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .then(
                                    if (day.isDone) {
                                        Modifier.background(StreakOrange)
                                    } else {
                                        Modifier.border(1.5.dp, colors.orangeBorder, CircleShape)
                                    }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (day.isDone) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_check),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        Text(
                            text = day.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(
    badge: BadgeItem,
    modifier: Modifier = Modifier,
) {
    val colors = MovitTheme.colors

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Lingkaran ikon bintang (didapat) / gembok (terkunci)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (badge.isUnlocked) colors.accentSoft else colors.subtle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(
                        if (badge.isUnlocked) R.drawable.ic_star else R.drawable.ic_lock
                    ),
                    contentDescription = null,
                    tint = if (badge.isUnlocked) colors.accent else colors.muted,
                    modifier = Modifier.size(22.dp),
                )
            }

            // Nama badge (minLines = 2 biar tinggi semua 6 kartu sama rata)
            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.text,
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2,
            )

            // Status: "Didapat" atau progres (misal "6 / 7 hari")
            Text(
                text = if (badge.isUnlocked) MovitStrings.Achievements.earned else badge.progressText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
