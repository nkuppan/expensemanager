package com.naveenapps.expensemanager.core.designsystem.ui.utils

import androidx.compose.runtime.Composable

/** The two entry points [IconAndColorComponent]'s Photo sheet needs — everything else (launcher
 * registration, the pending capture Uri, the runtime permission check) is handled internally. */
data class ImagePickerActions(
    val onCaptureRequested: () -> Unit,
    val onGalleryRequested: () -> Unit,
)

/**
 * The platform's camera and gallery picker for shared screens, or null where there is none (shared
 * components then hide their photo options). Android returns [rememberImagePickerActions]'
 * launchers (OpenSpec change move-remaining-designsystem-components-to-common, design D6); iOS
 * PHPicker and the camera (change add-ios-photos).
 *
 * @param createCaptureUri destination for a full-resolution camera capture, as a string.
 * @param onImagePicked called with the picked or captured image's Uri string.
 */
@Composable
expect fun rememberPlatformImagePicker(
    createCaptureUri: () -> String,
    onImagePicked: (String) -> Unit,
): ImagePickerActions?
