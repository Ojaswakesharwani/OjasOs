package com.ojasos.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ojasos.composeapp.generated.resources.Res
import ojasos.composeapp.generated.resources.pippo_avatar
import org.jetbrains.compose.resources.painterResource

@Composable
expect fun rememberCustomAvatarPainter(uriString: String?): Painter?

@Composable
fun CallerAvatar(
    customAvatarUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp
) {
    val customPainter = rememberCustomAvatarPainter(customAvatarUri)
    val painter = customPainter ?: painterResource(Res.drawable.pippo_avatar)

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF261B16))
            .then(
                if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, CircleShape)
                else Modifier
            )
    ) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
