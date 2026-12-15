package com.naveenapps.expensemanager.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.naveenapps.expensemanager.core.designsystem.em.EmIconButton
import com.naveenapps.expensemanager.core.designsystem.em.EmText
import com.naveenapps.expensemanager.core.designsystem.em.EmTextRole
import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.a11y_close
import com.naveenapps.expensemanager.core.designsystem.resources.attachment_position
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import com.naveenapps.expensemanager.core.designsystem.theme.ExpenseManagerPreviewTheme
import org.jetbrains.compose.resources.stringResource

private const val MAX_ZOOM = 5f
private const val DOUBLE_TAP_ZOOM = 2.5f

// A photo viewer is dark in both themes, like the system gallery, so the picture stands out.
private val ViewerBackground = Color.Black
private val ViewerContent = Color.White

/**
 * Full-screen viewer for a transaction's attachments: swipe between them, pinch or double-tap
 * to zoom, drag to pan while zoomed. Opens on [initialIndex]; back or Close calls [onDismiss].
 */
@Composable
fun AttachmentViewer(
    imagePaths: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit,
) {
    if (imagePaths.isEmpty()) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        AttachmentViewerContent(
            imagePaths = imagePaths,
            initialIndex = initialIndex.coerceIn(0, imagePaths.lastIndex),
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun AttachmentViewerContent(
    imagePaths: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = initialIndex) { imagePaths.size }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ViewerBackground),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { imagePaths[it] },
        ) { page ->
            ZoomableImage(
                imagePath = imagePaths[page],
                contentDescription = stringResource(Res.string.attachment_position, page + 1, imagePaths.size),
                // Back to the whole picture once the user has swiped to another one.
                isCurrentPage = pagerState.settledPage == page,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = EmTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = stringResource(Res.string.a11y_close),
                onClick = onDismiss,
                tint = ViewerContent,
            )
            if (imagePaths.size > 1) {
                EmText(
                    text = "${pagerState.currentPage + 1} / ${imagePaths.size}",
                    color = ViewerContent,
                    role = EmTextRole.ItemTitle,
                )
            }
        }
    }
}

@Composable
private fun ZoomableImage(
    imagePath: String,
    contentDescription: String,
    isCurrentPage: Boolean,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }

    fun clamp(value: Offset, atScale: Float): Offset {
        val maxX = size.width * (atScale - 1f) / 2f
        val maxY = size.height * (atScale - 1f) / 2f
        return Offset(value.x.coerceIn(-maxX, maxX), value.y.coerceIn(-maxY, maxY))
    }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) {
            scale = 1f
            offset = Offset.Zero
        }
    }

    AsyncImage(
        model = imagePath,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { size = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tap ->
                        if (scale > 1f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            // Zoom in on the tapped point.
                            val center = Offset(size.width / 2f, size.height / 2f)
                            scale = DOUBLE_TAP_ZOOM
                            offset = clamp((center - tap) * (DOUBLE_TAP_ZOOM - 1f), DOUBLE_TAP_ZOOM)
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                // Pinch to zoom, drag to pan while zoomed. A one-finger drag at normal size is
                // left unconsumed so the pager still swipes to the next attachment.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pinching = event.changes.count { it.pressed } > 1
                        if (pinching || scale > 1f) {
                            val newScale = (scale * event.calculateZoom()).coerceIn(1f, MAX_ZOOM)
                            offset = if (newScale == 1f) Offset.Zero else clamp(offset + event.calculatePan(), newScale)
                            scale = newScale
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            },
    )
}

@Preview
@Composable
private fun AttachmentViewerPreview() {
    ExpenseManagerPreviewTheme(padding = 0.dp) {
        AttachmentViewerContent(imagePaths = listOf("", ""), initialIndex = 0, onDismiss = {})
    }
}
