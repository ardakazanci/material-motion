package io.github.ardakazanci.materialmotion

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RememberMaterialMotionTest {
    @get:Rule
    val rule = createComposeRule()

    private var motionScheme by mutableStateOf(MotionScheme.standard())
    private var density by mutableStateOf(Density(2f))
    private var layoutDirection by mutableStateOf(LayoutDirection.Ltr)
    private var recomposeKey by mutableIntStateOf(0)

    /** The instance returned by each composition, in order. */
    private val instances = mutableListOf<MaterialMotion>()

    @Before
    fun setContent() {
        rule.setContent {
            MaterialTheme(motionScheme = motionScheme) {
                CompositionLocalProvider(
                    LocalDensity provides density,
                    LocalLayoutDirection provides layoutDirection,
                ) {
                    recomposeKey
                    instances += rememberMaterialMotion()
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun readsTheThemeDensityAndLayoutDirection() {
        val motion = instances.last()

        assertSame(motionScheme, motion.motionScheme)
        assertEquals(density, motion.density)
        assertEquals(layoutDirection, motion.layoutDirection)
    }

    @Test
    fun recomposingWithTheSameInputsKeepsTheInstance() {
        val (before, after) = recomposeAfter { recomposeKey++ }

        assertSame(before, after)
    }

    @Test
    fun newMotionSchemeUpdatesTheInstance() {
        val (before, after) = recomposeAfter { motionScheme = MotionScheme.expressive() }

        assertNotSame(before, after)
        assertSame(motionScheme, after.motionScheme)
    }

    @Test
    fun newDensityUpdatesTheInstance() {
        val (before, after) = recomposeAfter { density = Density(3f) }

        assertNotSame(before, after)
        assertEquals(Density(3f), after.density)
    }

    @Test
    fun newLayoutDirectionUpdatesTheInstance() {
        val (before, after) = recomposeAfter { layoutDirection = LayoutDirection.Rtl }

        assertNotSame(before, after)
        assertEquals(LayoutDirection.Rtl, after.layoutDirection)
    }

    /** Applies [change] and returns the instances from before and after the recomposition. */
    private fun recomposeAfter(change: () -> Unit): Pair<MaterialMotion, MaterialMotion> {
        val before = instances.last()
        val compositions = instances.size
        rule.runOnIdle(change)
        rule.waitForIdle()
        assertEquals("Number of recompositions", 1, instances.size - compositions)
        return before to instances.last()
    }
}
