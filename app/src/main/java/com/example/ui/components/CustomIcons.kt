package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object CustomIcons {
    val Mic: ImageVector by lazy {
        ImageVector.Builder(
            name = "Mic",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            stroke = null,
            strokeLineWidth = 0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter,
            strokeLineMiter = 4f,
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12f, 2f)
            curveTo(9.79f, 2f, 8f, 3.79f, 8f, 6f)
            verticalLineTo(12f)
            curveTo(8f, 14.21f, 9.79f, 16f, 12f, 16f)
            curveTo(14.21f, 16f, 16f, 14.21f, 16f, 12f)
            verticalLineTo(6f)
            curveTo(16f, 3.79f, 14.21f, 2f, 12f, 2f)
            close()
            moveTo(19f, 11f)
            horizontalLineTo(17f)
            curveTo(17f, 13.76f, 14.76f, 16f, 12f, 16f)
            curveTo(9.24f, 16f, 7f, 13.76f, 7f, 11f)
            horizontalLineTo(5f)
            curveTo(5f, 14.42f, 7.72f, 17.23f, 11f, 17.72f)
            verticalLineTo(21f)
            horizontalLineTo(13f)
            verticalLineTo(17.72f)
            curveTo(16.28f, 17.23f, 19f, 14.42f, 19f, 11f)
            close()
        }.build()
    }

    val Stop: ImageVector by lazy {
        ImageVector.Builder(
            name = "Stop",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(6f, 6f)
            horizontalLineTo(18f)
            verticalLineTo(18f)
            horizontalLineTo(6f)
            close()
        }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(6f, 19f)
            horizontalLineTo(10f)
            verticalLineTo(5f)
            horizontalLineTo(6f)
            close()
            moveTo(14f, 5f)
            verticalLineTo(19f)
            horizontalLineTo(18f)
            verticalLineTo(5f)
            close()
        }.build()
    }

    val Edit: ImageVector by lazy {
        ImageVector.Builder(
            name = "Edit",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(3f, 17.25f)
            verticalLineTo(21f)
            horizontalLineTo(6.75f)
            lineTo(17.81f, 9.94f)
            lineTo(14.06f, 6.19f)
            lineTo(3f, 17.25f)
            close()
            moveTo(20.71f, 7.04f)
            curveTo(21.1f, 6.65f, 21.1f, 6.02f, 20.71f, 5.63f)
            lineTo(18.37f, 3.29f)
            curveTo(17.98f, 2.9f, 17.35f, 2.9f, 16.96f, 3.29f)
            lineTo(15.13f, 5.12f)
            lineTo(18.88f, 8.87f)
            lineTo(20.71f, 7.04f)
            close()
        }.build()
    }

    val Trim: ImageVector by lazy {
        ImageVector.Builder(
            name = "Trim",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(17f, 15f)
            curveTo(16.17f, 15f, 15.42f, 15.42f, 15f, 16.08f)
            lineTo(10.5f, 13.58f)
            curveTo(10.83f, 12.83f, 10.83f, 11.17f, 10.5f, 10.42f)
            lineTo(15f, 7.92f)
            curveTo(15.42f, 8.58f, 16.17f, 9f, 17f, 9f)
            curveTo(18.66f, 9f, 20f, 7.66f, 20f, 6f)
            curveTo(20f, 4.34f, 18.66f, 3f, 17f, 3f)
            curveTo(15.34f, 3f, 14f, 4.34f, 14f, 6f)
            curveTo(14f, 6.42f, 14.09f, 6.81f, 14.25f, 7.17f)
            lineTo(9.75f, 9.67f)
            curveTo(9.33f, 9.01f, 8.58f, 8.58f, 7.67f, 8.58f)
            curveTo(6.01f, 8.58f, 4.67f, 9.92f, 4.67f, 11.58f)
            curveTo(4.67f, 13.24f, 6.01f, 14.58f, 7.67f, 14.58f)
            curveTo(8.58f, 14.58f, 9.33f, 14.15f, 9.75f, 13.49f)
            lineTo(14.25f, 15.99f)
            curveTo(14.09f, 16.35f, 14f, 16.74f, 14f, 17.16f)
            curveTo(14f, 18.82f, 15.34f, 20.16f, 17f, 20.16f)
            curveTo(18.66f, 20.16f, 20f, 18.82f, 20f, 17.16f)
            curveTo(20f, 15.5f, 18.66f, 15f, 17f, 15f)
            close()
        }.build()
    }

    val Merge: ImageVector by lazy {
        ImageVector.Builder(
            name = "Merge",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(17f, 20.41f)
            lineTo(18.41f, 19f)
            lineTo(15f, 15.59f)
            verticalLineTo(13f)
            horizontalLineTo(13f)
            verticalLineTo(10f)
            curveTo(13f, 8.34f, 14.34f, 7f, 16f, 7f)
            horizontalLineTo(18f)
            verticalLineTo(9f)
            lineTo(21f, 6f)
            lineTo(18f, 3f)
            verticalLineTo(5f)
            horizontalLineTo(16f)
            curveTo(13.24f, 5f, 11f, 7.24f, 11f, 10f)
            verticalLineTo(13f)
            horizontalLineTo(9f)
            verticalLineTo(15.59f)
            lineTo(5.59f, 19f)
            lineTo(7f, 20.41f)
            lineTo(10.41f, 17f)
            horizontalLineTo(13.59f)
            lineTo(17f, 20.41f)
            close()
        }.build()
    }

    val Wave: ImageVector by lazy {
        ImageVector.Builder(
            name = "Wave",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(13f, 2f)
            horizontalLineTo(11f)
            verticalLineTo(22f)
            horizontalLineTo(13f)
            close()
            moveTo(9f, 5f)
            horizontalLineTo(7f)
            verticalLineTo(19f)
            horizontalLineTo(9f)
            close()
            moveTo(5f, 9f)
            horizontalLineTo(3f)
            verticalLineTo(15f)
            horizontalLineTo(5f)
            close()
            moveTo(17f, 5f)
            horizontalLineTo(15f)
            verticalLineTo(19f)
            horizontalLineTo(17f)
            close()
            moveTo(21f, 9f)
            horizontalLineTo(19f)
            verticalLineTo(15f)
            horizontalLineTo(21f)
            close()
        }.build()
    }
}
