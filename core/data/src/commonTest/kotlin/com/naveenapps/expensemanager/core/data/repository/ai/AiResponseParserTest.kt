package com.naveenapps.expensemanager.core.data.repository.ai

import com.naveenapps.expensemanager.core.model.ai.AiAdviceKind
import com.naveenapps.expensemanager.core.model.ai.AiDirection
import com.naveenapps.expensemanager.core.model.ai.AiInsightKind
import com.naveenapps.expensemanager.core.repository.AiException
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** The gateway envelope is the only place numbers/text cross the boundary; it has no money fields. */
class AiResponseParserTest {

    @Test
    fun suggestionsAreMappedAndInvalidRowsAreDropped() {
        val body = """{"schema_version":1,"suggestions":[
            {"category_id":"food","confidence":0.9},
            {"category_id":"","confidence":0.5},
            {"category_id":"rent","confidence":2.0}
        ]}"""
        assertEquals(
            listOf("food"),
            AiResponseParser.suggestions(body).map { it.categoryId },
        )
    }

    @Test
    fun unknownInsightKindsAreSkippedAndDirectionsAreNormalised() {
        val body = """{"schema_version":1,"insights":[
            {"kind":"category_spike","category_id":"food","direction":"INCREASE"},
            {"kind":"future_kind","category_id":"rent"}
        ],"narrative":"  "}"""
        val analysis = AiResponseParser.analysis(body)
        assertEquals(listOf(AiInsightKind.CATEGORY_SPIKE), analysis.insights.map { it.kind })
        assertEquals(AiDirection.UP, analysis.insights.single().direction)
        assertEquals(null, analysis.narrative)
    }

    @Test
    fun adviceAndChatAreMappedWithoutReadingNumbers() {
        val adviceBody = """{"schema_version":1,"advice":{"kind":"decrease","category_id":"food","limit_bucket":"mid"},"generated_at":42}"""
        val advice = AiResponseParser.budgetAdvice(adviceBody, "b1")
        assertEquals("b1", advice.budgetId)
        assertEquals(AiAdviceKind.DECREASE, advice.kind)
        assertEquals(42L, advice.generatedAt)

        val chat = AiResponseParser.chat(
            """{"schema_version":1,"reply":{"text":"Try cooking at home","actions":[{"type":"budget","target_id":"b1"}]}}""",
        )
        assertEquals("Try cooking at home", chat.text)
        assertEquals("b1", chat.actions.single().targetId)
    }

    @Test
    fun transactionDraftIsExtractedWithDayOffset() {
        val draft = AiResponseParser.draft(
            """{"schema_version":1,"draft":{"type":"EXPENSE","amount":30000.0,"category_key":"clothing","day_offset":0,"notes":"cloth purchase"}}""",
        )
        assertEquals(30000.0, draft.amount)
        assertEquals("clothing", draft.categoryKey)
        assertEquals(0, draft.dayOffset)
        assertEquals("cloth purchase", draft.notes)
    }

    @Test
    fun unsupportedSchemaFailsClosed() {
        val exception = assertFailsWith<AiException> {
            AiResponseParser.suggestions("""{"schema_version":99,"suggestions":[]}""")
        }
        assertEquals(AiFailureReason.INVALID_RESPONSE, exception.reason)
    }
}
