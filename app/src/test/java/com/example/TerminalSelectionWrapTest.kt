package com.example

import com.example.terminal.TerminalCell
import com.example.terminal.TerminalGridPoint
import com.example.terminal.TerminalGridSelection
import com.example.terminal.TerminalScreenBuffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TerminalSelectionWrapTest {
    private fun row(text: String, cols: Int = 5): List<TerminalCell> =
        List(cols) { i -> if (i < text.length) TerminalCell(char = text[i]) else TerminalCell.EMPTY }

    // "abcde" + "fgh" is one wrapped line, "next" is a separate line.
    private val buffer = TerminalScreenBuffer(
        cols = 5,
        rows = 3,
        cursorRow = 0,
        cursorCol = 0,
        visibleRows = listOf(row("abcde"), row("fgh"), row("next")),
        visibleWraps = listOf(true, false, false)
    )

    @Test
    fun wrappedRowsAreJoinedWithoutNewline() {
        val sel = TerminalGridSelection(TerminalGridPoint(0, 0), TerminalGridPoint(1, 4))
        assertEquals("abcdefgh", sel.extractText(buffer))
    }

    @Test
    fun separateLinesKeepTheirNewline() {
        val sel = TerminalGridSelection(TerminalGridPoint(0, 0), TerminalGridPoint(2, 4))
        assertEquals("abcdefgh\nnext", sel.extractText(buffer))
    }

    @Test
    fun withoutWrapInfoBehavesAsBefore() {
        val plain = buffer.copy(visibleWraps = emptyList())
        val sel = TerminalGridSelection(TerminalGridPoint(0, 0), TerminalGridPoint(1, 4))
        assertEquals("abcde\nfgh", sel.extractText(plain))
    }

    @Test
    fun logicalLineCoversAllWrappedRows() {
        val sel = TerminalGridSelection.logicalLine(buffer, 1)
        assertNotNull(sel)
        assertEquals(TerminalGridPoint(0, 0), sel!!.start)
        assertEquals("abcdefgh", sel.extractText(buffer))
        assertEquals("next", TerminalGridSelection.logicalLine(buffer, 2)!!.extractText(buffer))
    }
}
