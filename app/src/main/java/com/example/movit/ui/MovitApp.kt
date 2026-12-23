package com.example.movit.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.movit.data.AuthRepository
import com.example.movit.data.OnboardingPrefs
import com.example.movit.ui.auth.ForgotPasswordScreen
import com.example.movit.ui.auth.LoginScreen
import com.example.movit.ui.auth.RegisterScreen
import com.example.movit.ui.main.MainScreen
import com.example.movit.ui.onboarding.OnboardingScreen
import com.example.movit.ui.splash.SplashScreen
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Modifier
import com.example.movit.ui.setup.SetupData
import com.example.movit.ui.setup.SetupScreen
import com.example.movit.ui.theme.MovitTheme

enum class AppScreen { SPLASH, ONBOARDING, LOGIN, REGISTER, FORGOT, SETUP,  MAIN }
@Composable
fun MovitApp() {
    val context = LocalContext.current
    val authRepo = remember { AuthRepository() }
    val onboardingPrefs = remember { OnboardingPrefs(context) }

    var screen by rememberSaveable { mutableStateOf(AppScreen.SPLASH) }
    when(screen){
        AppScreen.SPLASH -> {
            LaunchedEffect(Unit) {
                delay(1500)   // tampil 1,5 detik
                screen = when {
                    authRepo.currentUserId != null -> AppScreen.MAIN

                    !onboardingPrefs.isDone()      -> AppScreen.ONBOARDING

                    else                           -> AppScreen.LOGIN
                }
            }
            SplashScreen()
        }
        AppScreen.LOGIN -> LoginScreen(
            onLoggedIn = { screen = AppScreen.MAIN},
            onRegisterClick = { screen = AppScreen.REGISTER },
            onForgotClick = {screen = AppScreen.FORGOT},
            onGuestClick = {screen = AppScreen.MAIN}
        )
        AppScreen.REGISTER -> RegisterScreen(
            onRegistered = { screen = AppScreen.SETUP },
            onLoginClick = { screen = AppScreen.LOGIN },
        )

        AppScreen.SETUP -> {
            var setup by remember { mutableStateOf(SetupData()) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MovitTheme.colors.background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                SetupScreen(
                    data = setup,
                    onLevelClick = { setup = setup.copy(level = it) },
                    onDurationClick = { setup = setup.copy(dailyMinutes = it) },
                    onInjuryAnswerClick = {
                        setup = setup.copy(
                            hasInjury = it,
                            injuryAreas = if (it) setup.injuryAreas else emptySet(),
                        )
                    },
                    onInjuryAreaClick = {
                        setup = setup.copy(
                            injuryAreas = if (it in setup.injuryAreas) setup.injuryAreas - it
                            else setup.injuryAreas + it
                        )
                    },
                    onStartClick = { screen = AppScreen.MAIN },
                )
            }
        }

        AppScreen.MAIN -> MainScreen(
            onLogout = {
                authRepo.signOut()
                screen = AppScreen.LOGIN
            },
        )

        AppScreen.FORGOT -> ForgotPasswordScreen(
            onBackClick = { screen = AppScreen.LOGIN }
        )
        AppScreen.ONBOARDING -> OnboardingScreen(
            onFinish = {
                onboardingPrefs.setDone()
                screen = AppScreen.LOGIN
            },
        )
    }


}