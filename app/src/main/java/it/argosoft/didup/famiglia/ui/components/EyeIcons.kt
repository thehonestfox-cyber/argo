package it.argosoft.didup.famiglia.ui.components

// File di appoggio: icone aggiuntive usate nella login (mostra/nascondi password).

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val EyeIcon: ImageVector by lazy {
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(
        stroke = SolidColor(Color(0xFF000000)),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        name = "Eye",
    ) {
        moveTo(2f, 12f)
        curveTo(4.5f, 7f, 8f, 4.5f, 12f, 4.5f)
        curveTo(16f, 4.5f, 19.5f, 7f, 22f, 12f)
        curveTo(19.5f, 17f, 16f, 19.5f, 12f, 19.5f)
        curveTo(8f, 19.5f, 4.5f, 17f, 2f, 12f)
        close()
        moveTo(12f, 9f)
        curveTo(13.66f, 9f, 15f, 10.34f, 15f, 12f)
        curveTo(15f, 13.66f, 13.66f, 15f, 12f, 15f)
        curveTo(10.34f, 15f, 9f, 13.66f, 9f, 12f)
        curveTo(9f, 10.34f, 10.34f, 9f, 12f, 9f)
        close()
    }.build()
}

val EyeOffIcon: ImageVector by lazy {
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(
        stroke = SolidColor(Color(0xFF000000)),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        name = "EyeOff",
    ) {
        moveTo(3f, 3f)
        lineTo(21f, 21f)
        moveTo(10.6f, 10.7f)
        curveTo(9.9f, 11.4f, 9.5f, 12.4f, 9.7f, 13.5f)
        curveTo(10.0f, 15.1f, 11.5f, 16.1f, 13.1f, 15.8f)
        curveTo(14.2f, 15.6f, 15.0f, 14.8f, 15.5f, 14.0f)
        moveTo(6.2f, 6.9f)
        curveTo(4.2f, 8.4f, 2.8f, 10.3f, 2f, 12f)
        curveTo(4.5f, 17f, 8f, 19.5f, 12f, 19.5f)
        curveTo(13.8f, 19.5f, 15.5f, 19.0f, 17.0f, 18.1f)
        moveTo(9.9f, 5.2f)
        curveTo(10.6f, 5.1f, 11.3f, 5f, 12f, 5f)
        curveTo(16f, 5f, 19.5f, 7.5f, 22f, 12f)
        curveTo(21.4f, 13.1f, 20.7f, 14.1f, 19.9f, 15.0f)
    }.build()
}
