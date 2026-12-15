package com.naveenapps.expensemanager.core.designsystem.ui.utils

import androidx.compose.runtime.Composable

@Composable
actual fun rememberPlatformImagePicker(
    createCaptureUri: () -> String,
    onImagePicked: (String) -> Unit,
): ImagePickerActions? = rememberImagePickerActions(createCaptureUri, onImagePicked)
