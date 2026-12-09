package it.argosoft.didup.famiglia.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Material 3 Expressive shapes: generous, friendly corner radii.
val DidUpShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

// Full-pill shape used by the expressive buttons and chips.
val PillShape = RoundedCornerShape(percent = 50)
val BlobShape = RoundedCornerShape(28.dp)
