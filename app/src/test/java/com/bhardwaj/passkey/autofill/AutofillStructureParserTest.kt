package com.bhardwaj.passkey.autofill

import android.text.InputType
import android.view.View
import com.bhardwaj.passkey.data.autofill.AutofillStructureParser
import com.bhardwaj.passkey.testing.FakeForms
import com.bhardwaj.passkey.testing.FakeNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 6.0.1: forms from other apps with null autofill hints crashed the autofill service (Crashlytics, 6.0.0:
 * NullPointerException in AutofillStructureParser.byHints).
 */
class AutofillStructureParserTest {
    private val passwordInput = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

    private val forms = FakeForms()

    /** The fields sit under one root layout, so the first is at position 1. */
    private fun form(vararg fields: FakeNode) = forms.structureOf(FakeNode(children = fields.toList()))

    @Test
    fun `a null hint is skipped and the hint after it still counts`() {
        val user = FakeNode(hints = listOf(null, View.AUTOFILL_HINT_USERNAME))
        val password = FakeNode(hints = listOf(null, View.AUTOFILL_HINT_PASSWORD))

        val fields = AutofillStructureParser.parse(form(user, password))

        assertEquals(listOf(1), forms.positionsOf(fields.usernameIds))
        assertEquals(listOf(2), forms.positionsOf(fields.passwordIds))
    }

    @Test
    fun `a field with only null hints is recognised by its input type and its name`() {
        val user = FakeNode(hints = listOf(null), idEntry = "login_email")
        val password = FakeNode(hints = listOf(null, null), inputType = passwordInput)

        val fields = AutofillStructureParser.parse(form(user, password))

        assertEquals(listOf(1), forms.positionsOf(fields.usernameIds))
        assertEquals(listOf(2), forms.positionsOf(fields.passwordIds))
        assertTrue(fields.isFillable)
    }

    @Test
    fun `a field with only null hints and nothing else to go on is ignored`() {
        assertFalse(AutofillStructureParser.parse(form(FakeNode(hints = listOf(null)))).isFillable)
    }

    @Test
    fun `saving a login from a form with null hints reads what was typed`() {
        val user = FakeNode(hints = listOf(null), idEntry = "username", text = "me")
        val password = FakeNode(hints = listOf(null), inputType = passwordInput, text = "pw")

        val saved = AutofillStructureParser.extractCredential(form(user, password))

        assertEquals(AutofillStructureParser.SavedCredential("me", "pw", null), saved)
    }

    @Test
    fun `null web page attributes are skipped and the name after them still counts`() {
        val password = FakeNode(attributes = listOf(null, null to null, "type" to null, "name" to "user_password"))
        val unnamed = FakeNode(attributes = listOf("name" to null))

        val fields = AutofillStructureParser.parse(form(password, unnamed))

        assertEquals(listOf(1), forms.positionsOf(fields.passwordIds))
        assertTrue(fields.usernameIds.isEmpty())
    }

    @Test
    fun `declared hints still win over the input type and the name`() {
        val field = FakeNode(
            hints = listOf(View.AUTOFILL_HINT_EMAIL_ADDRESS),
            inputType = passwordInput,
            idEntry = "password"
        )

        val fields = AutofillStructureParser.parse(form(field))

        assertEquals(listOf(1), forms.positionsOf(fields.usernameIds))
        assertTrue(fields.passwordIds.isEmpty())
    }
}
