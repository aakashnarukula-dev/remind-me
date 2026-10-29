package com.gurthuchey.design.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring

/**
 * Standard spring specs. Values follow the Material 3 Expressive motion scheme
 * (spatial: damping 0.9, stiffness 700; effects: damping 1.0, stiffness 1600).
 * Spatial springs move/resize things; effects springs fade/recolour them.
 */
object Motion {
    fun <T> spatial(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 700f)
    fun <T> effects(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 1600f)
}
