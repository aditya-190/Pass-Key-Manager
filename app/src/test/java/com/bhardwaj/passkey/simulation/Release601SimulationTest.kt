package com.bhardwaj.passkey.simulation

import android.text.InputType
import android.view.View
import com.bhardwaj.passkey.data.autofill.AutofillStructureParser
import com.bhardwaj.passkey.testing.FakeForms
import com.bhardwaj.passkey.testing.FakeNode
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Feature workflow step 3 for 6.0.1 (null autofill hints): seeded forms as careless apps build them, with null, blank
 * and unknown hints, null attributes and nested layouts. Every failure names its seed.
 */
class Release601SimulationTest {
    @Test
    fun `no form crashes the parser, and nulls never change what it finds`() {
        val failures = (0 until SEEDS).mapNotNull { seed ->
            runCatching { check(seed) }.exceptionOrNull()?.let { "seed $seed: $it" }
        }
        println("Release601SimulationTest: ${SEEDS - failures.size} passed, ${failures.size} failed of $SEEDS")
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    private val forms = FakeForms()

    private fun check(seed: Int) {
        val form = Random(seed).node(depth = 0)
        // The same form with every null taken out must be read the same way.
        assertEquals(read(form.withoutNulls()), read(form))
    }

    /** What the parser finds: username and password fields by position, and the login it would save. */
    private fun read(form: FakeNode): Triple<List<Int>, List<Int>, AutofillStructureParser.SavedCredential?> {
        val structure = forms.structureOf(form)
        val fields = AutofillStructureParser.parse(structure)
        return Triple(
            forms.positionsOf(fields.usernameIds),
            forms.positionsOf(fields.passwordIds),
            AutofillStructureParser.extractCredential(structure)
        )
    }

    private fun FakeNode.withoutNulls(): FakeNode = copy(
        hints = hints?.filterNotNull(),
        attributes = attributes?.filterNotNull()?.filter { it.first != null },
        children = children.map { it.withoutNulls() }
    )

    private fun Random.node(depth: Int): FakeNode = FakeNode(
        hints = maybe { List(nextInt(4)) { HINTS.random(this) } },
        inputType = INPUT_TYPES.random(this),
        idEntry = maybe { NAMES.random(this) },
        hint = maybe { NAMES.random(this) },
        attributes = maybe { List(nextInt(4)) { maybe { ATTRIBUTES.random(this) to maybe { NAMES.random(this) } } } },
        text = maybe { TEXTS.random(this) },
        children = if (depth < MAX_DEPTH) List(nextInt(4)) { node(depth + 1) } else emptyList()
    )

    private fun <T> Random.maybe(block: () -> T): T? = if (nextBoolean()) block() else null

    private companion object {
        const val SEEDS = 1_500
        const val MAX_DEPTH = 2
        val HINTS = listOf(
            null, null, "", " ", View.AUTOFILL_HINT_PASSWORD, View.AUTOFILL_HINT_USERNAME, "emailAddress", "off",
            "PASSWORD", "vendor:current-password", "smsOTPCode", "كلمة المرور", "🔑"
        )
        val NAMES = listOf("", " ", "password", "user_password", "login_email", "Phone", "search", "पासवर्ड", "🔒", "x")
        val ATTRIBUTES = listOf(null, "name", "name", "type", "id", "")
        val TEXTS = listOf("", " ", "me", "p@ss wörd", "🔐🔐", "x".repeat(10_000))
        val INPUT_TYPES = listOf(
            0,
            InputType.TYPE_CLASS_TEXT,
            InputType.TYPE_CLASS_NUMBER,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
        )
    }
}
