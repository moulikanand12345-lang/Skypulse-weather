package com.example.ui.lenis

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Lenis Motion Engine for Jetpack Compose.
 * Emulates the signature Lenis smooth scrolling, momentum damping,
 * and buttery interpolated physics for UI elements, Dynamic Island, and gestures.
 */
object LenisMotionEngine {

    // Lenis signature cubic-bezier easing curve (buttery smooth deceleration)
    val Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val ElasticEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    // Lenis Smooth Spring (high damping, gentle inertia, zero jarring snaps)
    fun <T> smoothSpring(
        stiffness: Float = Spring.StiffnessLow,
        dampingRatio: Float = 0.85f,
        visibilityThreshold: T? = null
    ): SpringSpec<T> = spring(
        dampingRatio = dampingRatio,
        stiffness = stiffness,
        visibilityThreshold = visibilityThreshold
    )

    // Lenis Dynamic Island Pill Spring (fluid expansion, subtle organic bounce)
    fun <T> pillSpring(
        stiffness: Float = 360f,
        dampingRatio: Float = 0.74f,
        visibilityThreshold: T? = null
    ): SpringSpec<T> = spring(
        dampingRatio = dampingRatio,
        stiffness = stiffness,
        visibilityThreshold = visibilityThreshold
    )

    // Lenis Fast Transition
    fun <T> snappySpring(
        stiffness: Float = Spring.StiffnessMediumLow,
        dampingRatio: Float = Spring.DampingRatioLowBouncy
    ): SpringSpec<T> = spring(
        dampingRatio = dampingRatio,
        stiffness = stiffness
    )

    // Lenis Interpolated Smooth Tween
    fun <T> smoothTween(durationMillis: Int = 380): TweenSpec<T> = tween(
        durationMillis = durationMillis,
        easing = Easing
    )

    /**
     * Linearly interpolates with damped cubic easing for smooth momentum tracking
     */
    fun lerp(start: Float, stop: Float, fraction: Float): Float {
        val clampedFraction = fraction.coerceIn(0f, 1f)
        val eased = Easing.transform(clampedFraction)
        return start + (stop - start) * eased
    }
}
