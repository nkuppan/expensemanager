package com.naveenapps.expensemanager.core.designsystem.ui.utils

import androidx.compose.runtime.Composable

/** No photo picker on iOS v1 (decided 14 Dec); shared screens hide their photo options. */
@Composable
actual fun rememberPlatformImagePicker(
    createCaptureUri: () -> String,
    onImagePicked: (String) -> Unit,
): ImagePickerActions? = null
