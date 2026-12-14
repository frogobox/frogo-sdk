package com.frogobox.ui.animation

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.frogobox.ui.animation.core.Attention
import com.frogobox.ui.animation.core.Fade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FrogoAnimationRegressionTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun testFadeOutRightAnimatesAlphaFromOneToZero() {
        val view = View(context).apply {
            layout(0, 0, 200, 100)
            alpha = 1f
        }

        val animatorSet = Fade.OutRight(view)
        val alphaAnimator = animatorSet.childAnimations
            .filterIsInstance<ObjectAnimator>()
            .firstOrNull { it.propertyName == "alpha" }

        assertNotNull("Fade.OutRight must include an alpha ObjectAnimator", alphaAnimator)
        animatorSet.start()
        assertEquals(1f, view.alpha, 0.001f)
        animatorSet.end()
        assertEquals(0f, view.alpha, 0.001f)
    }

    @Test
    fun testAttentionShakeAnimatesTranslationXNotScale() {
        val view = View(context)
        val animatorSet = Attention.Shake(view)
        val objectAnimators = animatorSet.childAnimations.filterIsInstance<ObjectAnimator>()

        assertTrue("Attention.Shake must create ObjectAnimators", objectAnimators.isNotEmpty())
        assertTrue(
            "Attention.Shake must animate translationX",
            objectAnimators.any { it.propertyName == "translationX" }
        )
        assertFalse(
            "Attention.Shake must not animate scaleX",
            objectAnimators.any { it.propertyName == "scaleX" }
        )
        assertFalse(
            "Attention.Shake must not animate scaleY",
            objectAnimators.any { it.propertyName == "scaleY" }
        )
    }

    @Test
    fun testSetRepeatModeRestartResetsRepeatModeAfterReverse() {
        val view = View(context)
        val animatorSet = Fade.In(view)
        val frogoAnimation = FrogoAnimation().apply {
            setAnimation(animatorSet)
            setDuration(100L)
            setRepeated(2)
            setRepeatModeReverse()
            setRepeatModeRestart()
        }

        frogoAnimation.start()

        val valueAnimators = animatorSet.childAnimations.filterIsInstance<ValueAnimator>()
        assertTrue(valueAnimators.isNotEmpty())
        valueAnimators.forEach { animator ->
            assertEquals(ValueAnimator.RESTART, animator.repeatMode)
            assertEquals(2, animator.repeatCount)
        }
        animatorSet.end()
    }
}
