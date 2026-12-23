package com.example.movit.ui.main

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.movit.R
import com.example.movit.ui.home.HomeScreen
import com.example.movit.ui.profile.AchievementsData
import com.example.movit.ui.profile.AchievementsScreen
import com.example.movit.ui.profile.ProfileScreen
import com.example.movit.ui.profile.UserProfile
import com.example.movit.ui.progress.ProgressData
import com.example.movit.ui.progress.ProgressPeriod
import com.example.movit.ui.progress.ProgressScreen
import com.example.movit.ui.theme.MovitStrings
import com.example.movit.ui.theme.MovitTheme

// Daftar tab di bottom nav: label + ikon
enum class MovitTab(val label: String, @DrawableRes val icon: Int) {
    BERANDA(MovitStrings.Nav.home, R.drawable.ic_home),
    LATIHAN(MovitStrings.Nav.exercises, R.drawable.ic_latihan),
    PROGRES(MovitStrings.Nav.progress, R.drawable.ic_progres),
    PROFIL(MovitStrings.Nav.profile, R.drawable.ic_profil),
}

@Composable
fun MainScreen(
    onLogout: () -> Unit,
) {
    // Tab yang sedang dipilih. Berubah → layar digambar ulang
    var selectedTab by rememberSaveable { mutableStateOf(MovitTab.BERANDA) }
    var showAchievements by rememberSaveable { mutableStateOf(false) }

    // Jika sedang buka halaman Pencapaian → tampil full screen tanpa bottom bar
    if (showAchievements) {
        BackHandler { showAchievements = false }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MovitTheme.colors.background)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            AchievementsScreen(
                data = AchievementsData(),
                onBackClick = { showAchievements = false },
            )
        }
        return
    }

    BackHandler(enabled = selectedTab != MovitTab.BERANDA) {
        selectedTab = MovitTab.BERANDA
    }

    Scaffold(
        containerColor = MovitTheme.colors.background,
        bottomBar = {
            MovitBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { tab -> selectedTab = tab },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            when (selectedTab) {
                MovitTab.BERANDA -> HomeScreen()
                MovitTab.LATIHAN -> Text("Daftar gerakan")
                MovitTab.PROGRES -> ProgressScreen(
                    data = ProgressData(period = ProgressPeriod.WEEK),
                )
                MovitTab.PROFIL -> ProfileScreen(
                    profile = UserProfile(
                        name = "Raka",
                        level = "Pemula",
                        joined = "November 2026",
                        totalSessions = 18,
                        streak = 6,
                        badges = 2,
                        programName = "Dasar Kekuatan",
                        dailyTargetMinutes = 15,
                    ),
                    onLogoutClick = onLogout,
                    onAchievementsClick = { showAchievements = true },
                )
            }
        }
    }
}

@Composable
fun MovitBottomBar(
    selectedTab: MovitTab,
    onTabSelected: (MovitTab) -> Unit,
) {
    Column {
        HorizontalDivider(thickness = 2.dp, color = MovitTheme.colors.border)
        NavigationBar(
            containerColor = MovitTheme.colors.surface,
            tonalElevation = 0.dp,
        ) {
            MovitTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = tab == selectedTab,
                    onClick = { onTabSelected(tab) },
                    icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MovitTheme.colors.accent,
                        selectedTextColor = MovitTheme.colors.accent,
                        indicatorColor = MovitTheme.colors.accentSoft,
                        unselectedIconColor = MovitTheme.colors.muted,
                        unselectedTextColor = MovitTheme.colors.muted,
                    ),
                )
            }
        }
    }
}