package com.example.movit.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.movit.R
import com.example.movit.ui.theme.Emerald500
import com.example.movit.ui.theme.MovitStrings
import com.example.movit.ui.theme.MovitTheme

enum class ProgressPeriod { WEEK, MONTH }

data class DailyBar(
    val dayLabel: String,
    val score: Int?,
    val isHighlight: Boolean = false,
)

data class SessionHistory(
    val id: String,
    val exerciseName: String,
    val whenText: String,
    val detailText: String,
    val score: Int,
)

//dari backend kirim progress data ini
data class ProgressData(
    val period: ProgressPeriod = ProgressPeriod.WEEK,
    val totalSessions: Int = 4,
    val totalMinutes: Int = 52,
    val avgPosture: Int = 84,
    val dateRange: String = "27 Okt – 2 Nov",
    val bars: List<DailyBar> = listOf(
        DailyBar("Sen", 78),
        DailyBar("Sel", null),
        DailyBar("Rab", 80),
        DailyBar("Kam", null),
        DailyBar("Jum", null),
        DailyBar("Sab", null),
        DailyBar("Min", 86, isHighlight = true),
    ),
    val history: List<SessionHistory> = listOf(
        SessionHistory("1", "Squat", "Hari ini", "30 rep", 86),
        SessionHistory("2", "Push-up", "Rabu", "24 rep", 80),
        SessionHistory("3", "Plank", "Senin", "3×20 detik", 78),
    ),
)

@Composable
fun ProgressScreen(
    data: ProgressData,
    onPeriodClick: (ProgressPeriod) -> Unit = {},
    onSessionClick: (SessionHistory) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MovitTheme.colors
    val isWeek = data.period == ProgressPeriod.WEEK
    val isMonth = data.period == ProgressPeriod.MONTH

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // --- 1. JUDUL "Progres" ---
        Text(
            text = MovitStrings.Progress.title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.text,
        )

        // --- 2. TAB PERIODE ("Minggu ini" | "Bulan ini") ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium) // clip itu curve
                .background(colors.subtle)
                .padding(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (isWeek) colors.surface else Color.Transparent)
                    .clickable { onPeriodClick(ProgressPeriod.WEEK) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = MovitStrings.Progress.thisWeek,
                    style = if (isWeek) MaterialTheme.typography.labelMedium
                    else MaterialTheme.typography.bodyMedium,
                    color = if (isWeek) colors.text else colors.muted,
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (isMonth) colors.surface else Color.Transparent)
                    .clickable { onPeriodClick(ProgressPeriod.MONTH) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = MovitStrings.Progress.thisMonth,
                    style = if (isMonth) MaterialTheme.typography.labelMedium
                    else MaterialTheme.typography.bodyMedium,
                    color = if (isMonth) colors.text else colors.muted,
                )
            }
        }

        // --- 3. 3 KARTU RINGKASAN ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatCard(
                value = data.totalSessions.toString(),
                label = MovitStrings.Progress.sessions,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            StatCard(
                value = data.totalMinutes.toString(),
                label = MovitStrings.Progress.minutes,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            StatCard(
                value = MovitStrings.Progress.percent(data.avgPosture),
                label = MovitStrings.Progress.avgPosture,
                isAccent = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // --- 4. KARTU GRAFIK SKOR POSTUR ---
        PostureChartCard(
            dateRange = data.dateRange,
            bars = data.bars,
        )

        // --- 5. DAFTAR RIWAYAT SESI ---
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = MovitStrings.Progress.sessionHistory,
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
            )

            data.history.forEach { session ->
                SessionHistoryCard(
                    session = session,
                    onClick = { onSessionClick(session) },
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    isAccent: Boolean = false,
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
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = if (isAccent) colors.accent else colors.text,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }
    }
}

@Composable
private fun PostureChartCard(
    dateRange: String,
    bars: List<DailyBar>,
) {
    val colors = MovitTheme.colors
    val maxBarHeight = 110.dp

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = MovitStrings.Progress.postureScore,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text,
                )
                Text(
                    text = dateRange,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                bars.forEach { bar ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (bar.score != null) {
                            Text(
                                text = bar.score.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (bar.isHighlight) colors.accent else colors.muted,
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(maxBarHeight * (bar.score.coerceIn(0, 100) / 100f))
                                    .clip(MaterialTheme.shapes.small)
                                    .background(if (bar.isHighlight) Emerald500 else colors.barSoft),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .background(colors.subtle),
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = bar.dayLabel,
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
private fun SessionHistoryCard(
    session: SessionHistory,
    onClick: () -> Unit,
) {
    val colors = MovitTheme.colors

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = session.exerciseName,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.text,
                )
                Text(
                    text = "${session.whenText} · ${session.detailText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = MovitStrings.Progress.percent(session.score),
                style = MaterialTheme.typography.titleSmall,
                color = colors.accent,
            )

            Spacer(Modifier.width(6.dp))

            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

