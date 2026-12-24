package com.naveenapps.expensemanager.feature.about

import androidx.compose.runtime.Composable
import com.naveenapps.expensemanager.feature.about.resources.Res
import com.naveenapps.expensemanager.feature.about.resources.about_us
import org.jetbrains.compose.resources.stringResource

/** The title of the About row in Settings. */
@Composable
fun aboutUsTitle(): String = stringResource(Res.string.about_us)
