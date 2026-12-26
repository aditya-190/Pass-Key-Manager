package com.bhardwaj.passkey.testing

import android.app.assist.AssistStructure
import android.util.Pair
import android.view.View
import android.view.ViewStructure
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import io.mockk.clearMocks
import io.mockk.every
import io.mockk.mockk

/**
 * One field or layout of another app's form. Everything nullable here can be null in a real tree: the other app
 * builds it, so its declared types promise nothing.
 */
data class FakeNode(
    val hints: List<String?>? = null,
    val inputType: Int = 0,
    val idEntry: String? = null,
    val hint: String? = null,
    /** HTML attributes; a null element is a null pair. */
    val attributes: List<kotlin.Pair<String?, String?>?>? = null,
    val text: String? = null,
    val children: List<FakeNode> = emptyList()
)

/**
 * Hands a [FakeNode] tree to the parser as the autofill framework would.
 *
 * The mocks are made once and pointed at each new form, because stubbing them per node runs a long simulation out of
 * memory. So a structure is only valid until the next [structureOf].
 */
class FakeForms {
    private val slots = mutableListOf<Slot>()
    private val pairs = mutableMapOf<kotlin.Pair<String?, String?>, Pair<String?, String?>>()
    private var used = 0
    private var root: Slot? = null

    private val window = mockk<AssistStructure.WindowNode> { every { rootViewNode } answers { root!!.view } }
    private val structure = mockk<AssistStructure> {
        every { windowNodeCount } returns 1
        every { getWindowNodeAt(0) } returns window
    }

    fun structureOf(form: FakeNode): AssistStructure {
        slots.forEach { it.forgetCalls() }
        clearMocks(window, structure, answers = false)
        used = 0
        root = place(form)
        return structure
    }

    /** Where fields sit in the current form, counted from the top (the root layout is 0). */
    fun positionsOf(ids: List<AutofillId>): List<Int> = ids.map { id -> slots.indexOfFirst { it.fieldId === id } }

    private fun place(node: FakeNode): Slot {
        if (used == slots.size) slots += Slot()
        val slot = slots[used++]
        slot.node = node
        slot.attributes = node.attributes?.map { pair -> pair?.let { pairs.getOrPut(it) { it.toAndroidPair() } } }
        slot.children = node.children.map { place(it) }
        return slot
    }

    private class Slot {
        var node = FakeNode()
        var attributes: List<Pair<String?, String?>?>? = null
        var children: List<Slot> = emptyList()

        val fieldId = mockk<AutofillId>()
        private val typed = mockk<AutofillValue> {
            every { isText } returns true
            every { textValue } answers { node.text!! }
        }
        private val html = mockk<ViewStructure.HtmlInfo> {
            every { attributes } answers { this@Slot.attributes }
        }
        val view: AssistStructure.ViewNode = mockk<AssistStructure.ViewNode> {
            every { webDomain } returns null
            every { autofillId } returns fieldId
            every { autofillType } returns View.AUTOFILL_TYPE_TEXT
            every { autofillHints } answers { node.hints?.toTypedArray() }
            every { inputType } answers { node.inputType }
            every { idEntry } answers { node.idEntry }
            every { hint } answers { node.hint }
            every { htmlInfo } answers { html.takeIf { this@Slot.attributes != null } }
            every { autofillValue } answers { typed.takeIf { node.text != null } }
            every { childCount } answers { this@Slot.children.size }
            every { getChildAt(any()) } answers { this@Slot.children[firstArg()].view }
        }

        fun forgetCalls() = clearMocks(view, typed, html, answers = false)
    }
}

/** android.util.Pair is a stub in unit tests: its constructor throws, so the fields are set directly. */
private fun kotlin.Pair<String?, String?>.toAndroidPair(): Pair<String?, String?> {
    val pair = mockk<Pair<String?, String?>>()
    listOf("first" to first, "second" to second).forEach { (name, value) ->
        Pair::class.java.getField(name).apply { isAccessible = true }.set(pair, value)
    }
    return pair
}
