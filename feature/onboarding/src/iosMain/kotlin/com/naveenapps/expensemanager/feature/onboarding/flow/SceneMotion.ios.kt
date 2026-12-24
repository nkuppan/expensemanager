package com.naveenapps.expensemanager.feature.onboarding.flow

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
internal actual fun animationsEnabled(): Boolean = !UIAccessibilityIsReduceMotionEnabled()
