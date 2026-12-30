package io.github.ardakazanci.materialmotion.sample

import android.graphics.Bitmap
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Plays the screens of the sample and records them for the README.
 *
 * The files are only written with `-PrecordReadme`. Otherwise this checks that the screens still
 * work and that each recording ends where it starts, so that it repeats without a jump.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h800dp-xhdpi")
class ReadmeRecordings(private val theme: String) {
    @get:Rule
    val rule = createComposeRule()

    private val redraws = mutableIntStateOf(0)

    @Test
    fun sharedAxis() = record("shared-axis", { SharedAxisScreen() }) {
        for (axis in listOf("X", "Y", "Z")) {
            click(axis)
            wait(millis = 300)
            click("Next")
            wait(millis = 1000)
        }
        for (axis in listOf("Z", "Y", "X")) {
            click(axis)
            wait(millis = 300)
            click("Previous")
            wait(millis = 1000)
        }
    }

    @Test
    fun fadeThrough() = record("fade-through", { FadeThroughScreen() }) {
        for (destination in listOf("Search", "Profile", "Home")) {
            wait(millis = 1000)
            click(destination)
        }
        wait(millis = 1000)
    }

    @Test
    fun fade() = record("fade", { FadeScreen() }) {
        wait(millis = 600)
        scrollDown()
        wait(millis = 1200)
        rule.onNodeWithContentDescription("Scroll to top").performClick()
        wait(millis = 1400)
    }

    private fun record(
        name: String,
        screen: @Composable () -> Unit,
        play: Recorder.() -> Unit,
    ) {
        rule.setContent { RecordingFrame { screen() } }
        val recorder = Recorder()
        val start = recorder.capture()
        recorder.play()
        assertTrue("$name has to end where it starts", recorder.capture().sameAs(start))
        val directory = System.getProperty("recordings.directory") ?: return
        File(directory, "$name-$theme.webp").writeBytes(recorder.encode())
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun RecordingFrame(content: @Composable () -> Unit) {
        SampleTheme(darkTheme = theme == "dark") {
            // Ripples run in real time instead of on the test clock, so they can't be recorded.
            CompositionLocalProvider(LocalRippleConfiguration provides null) {
                Surface(
                    modifier = Modifier
                        .testTag(RecordingTag)
                        .size(320.dp, 360.dp)
                        .drawBehind { redraws.intValue },
                    content = content,
                )
            }
        }
    }

    /** Controls the screen, and records a frame each time that the clock moves on. */
    private inner class Recorder {
        private val frame = rule.onNodeWithTag(RecordingTag)
        private val video: AnimatedWebP

        init {
            rule.waitForIdle()
            rule.mainClock.autoAdvance = false
            val size = frame.fetchSemanticsNode().size
            video = AnimatedWebP(size.width, size.height)
            // Without this, Robolectric can capture a blank screen until something changes.
            redraws.intValue++
            rule.mainClock.advanceTimeByFrame()
        }

        fun click(text: String) {
            rule.onNodeWithText(text).performClick()
        }

        fun wait(millis: Int) = repeat(millis / FrameMillis) {
            rule.mainClock.advanceTimeByFrame()
            video.addFrame(capture(), FrameMillis)
        }

        fun scrollDown() {
            frame.performTouchInput { down(center) }
            repeat(20) {
                frame.performTouchInput { moveBy(Offset(0f, -20.dp.toPx())) }
                wait(FrameMillis)
            }
            frame.performTouchInput { up() }
        }

        fun capture(): Bitmap = frame.captureToImage().asAndroidBitmap()

        fun encode(): ByteArray = video.encode()
    }

    companion object {
        private const val RecordingTag = "recording"
        private const val FrameMillis = 16

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun themes(): List<Array<Any>> = listOf(arrayOf("light"), arrayOf("dark"))
    }
}
