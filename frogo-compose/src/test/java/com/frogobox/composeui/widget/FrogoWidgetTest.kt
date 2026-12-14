package com.frogobox.composeui.widget

import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.ComposeView
import com.frogobox.composeui.fireworks.FrogoFireworksStateCompose
import com.frogobox.composeui.template.empty.FrogoEmptyState
import com.frogobox.composeui.theme.FrogoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class FrogoWidgetTest {

    // =============================================================================================
    // FIREWORKS PHYSICS & SIMULATION TESTS
    // =============================================================================================

    @Test
    fun testFireworksStateExplodeAndPhysicsUpdate() {
        val state = FrogoFireworksStateCompose()
        assertEquals(0, state.particles.size)
        assertEquals(0L, state.frameTick)

        // Explode with 20 particles
        state.explode(100f, 200f, count = 20)
        assertEquals(20, state.particles.size)

        val firstParticle = state.particles[0]
        val initialAge = firstParticle.age

        // Simulate 16ms elapsed time (1 frame at 60fps)
        state.update(16L)

        // Verify that elapsed time updates particle age, alpha decays, and frameTick increments
        assertTrue("Particle age should advance", firstParticle.age > initialAge)
        assertTrue("Particle alpha should be <= 1f", firstParticle.alpha <= 1f)
        assertEquals("frameTick should increment after update", 1L, state.frameTick)

        // Zero or negative elapsedMillis should be ignored
        state.update(0L)
        assertEquals(1L, state.frameTick)
    }

    @Test
    fun testFireworksParticleLifetimeExpiration() {
        val state = FrogoFireworksStateCompose()
        state.explode(50f, 50f, count = 5)
        assertEquals(5, state.particles.size)

        // Simulate advancing time past particle maximum lifetime (2000ms)
        state.update(3000L)

        // All expired particles should be cleaned up
        assertEquals(0, state.particles.size)
    }

    @Test
    fun testFireworksEmissionControl() {
        val state = FrogoFireworksStateCompose()
        state.startEmit(50f, 50f, rateMillis = 5L)
        assertTrue(state.isEmitting)

        // Deterministic elapsed update triggers emission immediately (lastEmitTime starts at 0L)
        state.update(20L)
        assertTrue("Particles should be emitted on update", state.particles.isNotEmpty())
        assertEquals(1L, state.frameTick)

        state.stopEmit()
        assertFalse(state.isEmitting)
    }

    @Test
    fun testFireworksEmptyColorsSafety() {
        val state = FrogoFireworksStateCompose()
        // Must not throw IllegalArgumentException from Random.nextInt(0)
        state.explode(10f, 20f, colors = emptyList(), count = 10)
        assertEquals(0, state.particles.size)

        state.startEmit(10f, 20f, colors = emptyList())
        assertFalse("startEmit with empty colors should not enable emitting", state.isEmitting)
    }

    // =============================================================================================
    // COMPOSE WIDGETS INTEGRATION & LIFECYCLE TESTS (Robolectric)
    // =============================================================================================

    @Test
    @Config(qualifiers = "w1080dp-h1920dp")
    fun testComposeWidgetsCompositionInRobolectric() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)

        composeView.setContent {
            FrogoTheme {
                Column {
                    FrogoButton(
                        text = "Test Button",
                        onClick = {}
                    )
                    FrogoCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        label = "Test Checkbox"
                    )
                    FrogoRadioButton(
                        selected = true,
                        onClick = {},
                        label = "Test Radio"
                    )
                    FrogoEmptyState(
                        title = "Empty State",
                        subtitle = "No data here"
                    )
                    FrogoAvatar(
                        initialText = "T"
                    )
                    FrogoCoilAvatar(
                        imageUrl = "",
                        initialText = "C"
                    )
                    com.frogobox.composeui.loadingindicator.FrogoLoadingIndicatorCompose()
                    FrogoSpacerHeight()
                }
            }
        }

        activity.setContentView(composeView)
        // Force layout pass to trigger composition
        composeView.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY)
        )
        composeView.layout(0, 0, 1080, 1920)
        shadowOf(Looper.getMainLooper()).idle()

        assertNotNull(composeView)
        assertTrue("ComposeView should have rendered child view", composeView.childCount > 0)
        assertEquals(1080, composeView.measuredWidth)
        assertEquals(1920, composeView.measuredHeight)
    }

    // =============================================================================================
    // COMPATIBILITY TESTS (Multi-API Level)
    // =============================================================================================

    @Test
    @Config(sdk = [24])
    fun testFireworksCompatibility_API24() {
        val state = FrogoFireworksStateCompose()
        state.explode(0f, 0f, count = 10)
        state.update(16L)
        assertEquals(10, state.particles.size)
    }

    @Test
    @Config(sdk = [34])
    fun testFireworksCompatibility_API34() {
        val state = FrogoFireworksStateCompose()
        state.explode(0f, 0f, count = 10)
        state.update(16L)
        assertEquals(10, state.particles.size)
    }
}
