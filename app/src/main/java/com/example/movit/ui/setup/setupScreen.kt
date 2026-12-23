package com.example.movit.ui.setup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.movit.R
import com.example.movit.ui.theme.Emerald700
import com.example.movit.ui.theme.MovitStrings
import com.example.movit.ui.theme.MovitTheme

// ---------- DATA ----------

enum class SetupLevel { BEGINNER, INTERMEDIATE }

enum class InjuryArea(val label: String) {
    KNEE(MovitStrings.Setup.areaKnee),
    SHOULDER(MovitStrings.Setup.areaShoulder),
    WAIST(MovitStrings.Setup.areaWaist),
    WRIST(MovitStrings.Setup.areaWrist),
    ANKLE(MovitStrings.Setup.areaAnkle),
}

data class SetupData(
    val level: SetupLevel? = null,
    val dailyMinutes: Int? = null,
    val hasInjury: Boolean? = null,
    val injuryAreas: Set<InjuryArea> = emptySet(),
) {
    // Tombol "Mulai latihan" aktif kalau semua bagian sudah diisi.
    val canStart: Boolean
        get() = level != null &&
                dailyMinutes != null &&
                hasInjury != null &&
                (hasInjury == false || injuryAreas.isNotEmpty())
}

private val presetMinutes = listOf(10, 15, 20)

// ---------- LAYAR ----------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(
    data: SetupData,
    onLevelClick: (SetupLevel) -> Unit = {},
    onDurationClick: (Int) -> Unit = {},
    onOtherDurationClick: () -> Unit = {},
    onInjuryAnswerClick: (Boolean) -> Unit = {},
    onInjuryAreaClick: (InjuryArea) -> Unit = {},
    onStartClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {

        // Bagian isi: bisa di-scroll, mengambil sisa tinggi layar
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = MovitStrings.Setup.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MovitTheme.colors.text,
                )
                Text(
                    text = MovitStrings.Setup.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MovitTheme.colors.muted,
                )
            }

            // 1. Level
            SetupSection(label = MovitStrings.Setup.levelLabel) {
                LevelCard(
                    number = 1,
                    title = MovitStrings.Common.levelBeginner,
                    description = MovitStrings.Setup.levelBeginnerDesc,
                    selected = data.level == SetupLevel.BEGINNER,
                    onClick = { onLevelClick(SetupLevel.BEGINNER) },
                )
                LevelCard(
                    number = 2,
                    title = MovitStrings.Common.levelIntermediate,
                    description = MovitStrings.Setup.levelIntermediateDesc,
                    selected = data.level == SetupLevel.INTERMEDIATE,
                    onClick = { onLevelClick(SetupLevel.INTERMEDIATE) },
                )
            }

            // 2. Target harian
            SetupSection(label = MovitStrings.Setup.dailyTargetLabel) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    presetMinutes.forEach { minutes ->
                        DurationChip(
                            minutes = minutes,
                            selected = data.dailyMinutes == minutes,
                            onClick = { onDurationClick(minutes) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OtherDurationChip(
                        selected = data.dailyMinutes != null &&
                                data.dailyMinutes !in presetMinutes,
                        onClick = onOtherDurationClick,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 3. Riwayat cedera
            SetupSection(label = MovitStrings.Setup.injuryQuestion) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChoiceButton(
                        text = MovitStrings.Common.yes,
                        selected = data.hasInjury == true,
                        onClick = { onInjuryAnswerClick(true) },
                        modifier = Modifier.weight(1f),
                    )
                    ChoiceButton(
                        text = MovitStrings.Common.no,
                        selected = data.hasInjury == false,
                        onClick = { onInjuryAnswerClick(false) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 4. Bagian tubuh (hanya muncul kalau jawab "Ya")
            if (data.hasInjury == true) {
                SetupSection(label = MovitStrings.Setup.injuryAreaLabel) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InjuryArea.entries.forEach { area ->
                            AreaChip(
                                text = area.label,
                                selected = area in data.injuryAreas,
                                onClick = { onInjuryAreaClick(area) },
                            )
                        }
                    }
                }
            }
        }

        // Tombol bawah: di luar area scroll, jadi selalu kelihatan
        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            MovitPrimaryButton(
                text = MovitStrings.Common.startWorkout,
                enabled = data.canStart,
                onClick = onStartClick,
            )
        }
    }
}

// ---------- KOMPONEN KECIL ----------

@Composable
private fun SetupSection(
    label: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MovitTheme.colors.text,
        )
        content()
    }
}

/** Dasar semua pilihan: warna & border berubah sesuai selected. */
@Composable
private fun SelectableSurface(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable () -> Unit,
) {
    val colors = MovitTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        color = if (selected) colors.accentSoft else colors.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.selected else colors.border,
        ),
        content = content,
    )
}

@Composable
private fun LevelCard(
    number: Int,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MovitTheme.colors
    SelectableSurface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Kotak nomor (pola ikon dalam kotak, 10.dp)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) colors.surface else colors.subtle),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$number",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) colors.accent else colors.muted,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.text,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
            RadioDot(selected = selected)
        }
    }
}

@Composable
private fun RadioDot(selected: Boolean) {
    val colors = MovitTheme.colors
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) colors.selected else Color.Transparent)
            .then(
                if (selected) Modifier
                else Modifier.background(colors.surface)
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
            )
        } else {
            // Lingkaran kosong: border dibuat dengan Surface tipis
            Surface(
                modifier = Modifier.size(22.dp),
                shape = CircleShape,
                color = colors.surface,
                border = BorderStroke(1.5.dp, colors.border),
            ) {}
        }
    }
}

@Composable
private fun DurationChip(
    minutes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MovitTheme.colors
    SelectableSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.height(64.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "$minutes",
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
            )
            Text(
                text = MovitStrings.Setup.minuteUnit,
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted,
            )
        }
    }
}

@Composable
private fun OtherDurationChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MovitTheme.colors
    SelectableSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.height(64.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_edit),
                contentDescription = null, // dekoratif, teksnya ada di bawah
                tint = colors.text,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = MovitStrings.Setup.otherDuration,
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted,
            )
        }
    }
}

@Composable
private fun ChoiceButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SelectableSurface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.height(48.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = MovitTheme.colors.text,
            )
        }
    }
}

@Composable
private fun AreaChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MovitTheme.colors
    SelectableSurface(
        selected = selected,
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (selected) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_filledchecked),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = colors.text,
            )
        }
    }
}

@Composable
private fun MovitPrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.medium
    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .height(56.dp)                              // 52 tombol + 4 bayangan
            .clip(shape)
            .background(MovitTheme.colors.buttonShadow),
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            color = Emerald700,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
        }
    }
}

// ---------- PREVIEW ----------

private val previewComplete = SetupData(
    level = SetupLevel.BEGINNER,
    dailyMinutes = 15,
    hasInjury = true,
    injuryAreas = setOf(InjuryArea.KNEE, InjuryArea.WRIST),
)

private val previewIncomplete = SetupData(
    level = SetupLevel.BEGINNER,
    dailyMinutes = 10,
)
