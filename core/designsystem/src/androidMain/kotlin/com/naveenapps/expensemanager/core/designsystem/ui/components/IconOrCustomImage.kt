package com.naveenapps.expensemanager.core.designsystem.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.naveenapps.expensemanager.core.designsystem.icons.emIconFor
import com.naveenapps.expensemanager.core.designsystem.theme.EmTheme
import org.jetbrains.compose.resources.vectorResource

/**
 * Single shared "photo or icon" content renderer, used everywhere an entity (category, account,
 * etc.) shows either a user-picked/captured [customImagePath] photo or its fallback vector [icon].
 *
 * A non-null [customImagePath] always renders as a plain (untinted, uncolored) circular photo
 * crop — see `IconAndColorComponent` for where this visual rule was decided. Callers only need to
 * provide the surrounding background/shape (a tinted circle, a rounded tile, etc.); this
 * composable is just the foreground content and fills whatever [modifier] it's given.
 */
@Composable
fun IconOrCustomImage(
    icon: String,
    modifier: Modifier = Modifier,
    customImagePath: String? = null,
    contentDescription: String? = null,
    tint: Color = Color.White,
) {
    if (customImagePath != null) {
        AsyncImage(
            model = customImagePath,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(EmTheme.shapes.pill),
        )
    } else {
        Image(
            modifier = modifier,
            imageVector = vectorResource(emIconFor(icon)),
            colorFilter = ColorFilter.tint(color = tint),
            contentDescription = contentDescription,
        )
    }
}
