package io.github.andyeap.nodev.ui.home

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Komposisi Home sesuai `DESIGN.md` bagian 6: dial di tengah ruang bebas, dock menempel ke dasar. */
@RunWith(RobolectricTestRunner::class)
class HomeLayoutTest {

    @get:Rule
    val rule = createComposeRule()

    private fun home(dial: DialState = DialState.On) {
        rule.setContent { NodevTheme { HomeScreen(HomeUiState(dial, false, false, null), {}, {}, {}, {}) } }
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `layar tinggi menaruh dock di dasar dan dial di tengah ruang bebas`() {
        home()

        val root = rule.onRoot().getBoundsInRoot()
        val dial = rule.onNodeWithContentDescription("Developer Options").getBoundsInRoot()
        val dock = rule.onNodeWithText("USB DEBUG").getBoundsInRoot()

        // padding dock 24dp + padding vertikal minimal NodevScreen 8dp (ruang cincin fokus)
        assertEquals((root.bottom - 32.dp).value, dock.bottom.value, 1f)
        val dialCenter = (dial.top.value + dial.bottom.value) / 2
        assertTrue("pusat dial $dialCenter dari ${root.height.value}", dialCenter / root.height.value in 0.35f..0.55f)
    }

    @Test
    @Config(qualifiers = "w360dp-h400dp")
    fun `layar pendek tidak menumpuk dial dan dock, sisanya bisa di-scroll`() {
        home()

        val dial = rule.onNodeWithContentDescription("Developer Options").getUnclippedBoundsInRoot()
        val dock = rule.onNodeWithText("USB DEBUG").getUnclippedBoundsInRoot()

        assertTrue("dock ${dock.top} di bawah dial ${dial.bottom}", dock.top >= dial.bottom)
        assertTrue("dial tidak boleh menyusut", (dial.bottom - dial.top) >= 220.dp)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `Home ON menjelaskan keadaan dan aksi dial`() {
        home(DialState.On)

        rule.onNodeWithText("Developer Options on").assertExists()
        rule.onNodeWithText("Tap to turn off. No restart.").assertExists()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `Home OFF menjelaskan keadaan dan aksi dial`() {
        home(DialState.Off)

        rule.onNodeWithText("Developer Options off").assertExists()
        rule.onNodeWithText("Tap to turn on. No restart.").assertExists()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `brand rata kiri dengan padding layar`() {
        home()

        assertEquals(16f, rule.onNodeWithText("NODEV").getBoundsInRoot().left.value, 1f)
    }
}
