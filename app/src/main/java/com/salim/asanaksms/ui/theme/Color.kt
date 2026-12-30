package com.salim.asanaksms.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// User requested gradient: linear-gradient(to right, rgb(250, 150, 0), rgb(250, 220, 0))
val AsanakAmber = Color(250, 150, 0)       // #FA9600
val AsanakYellow = Color(250, 220, 0)      // #FADC00

val AsanakHorizontalGradient = Brush.horizontalGradient(
    colors = listOf(AsanakAmber, AsanakYellow)
)

val AsanakCanvas = Color(0xFFF7F6F2)
val AsanakSurface = Color(0xFFFFFFFF)
val AsanakHairline = Color(0xFFE6E2D8)
val AsanakInk = Color(0xFF181611)
val AsanakMuted = Color(0xFF645F54)
val AsanakSuccessBg = Color(0xFFEDF7EE)
val AsanakSuccessText = Color(0xFF1B5E20)
val AsanakErrorBg = Color(0xFFFCEEEE)
val AsanakErrorText = Color(0xFF9E1C1C)
