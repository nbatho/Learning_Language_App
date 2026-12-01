package com.example.languagelearning

import androidx.compose.ui.graphics.Color
import com.example.languagelearning.feature.chat.screens.ChatBlock
import com.example.languagelearning.feature.chat.screens.buildInlineMarkdown
import com.example.languagelearning.feature.chat.screens.formatMessageTime
import com.example.languagelearning.feature.chat.screens.parseChatMarkdown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatMessageRendererTest {

    @Test
    fun parsesHeadingsListsQuotesCodeBlocksTablesAndDividers() {
        val sample = """
            ### Cách dùng 吗 và 呢

            Đây là câu giải thích ngắn gọn.

            - **吗 (ma):** Dùng cho câu hỏi có/không.
            - **呢 (ne):** Dùng để hỏi lại ("còn bạn thì sao?").

            1. Đặt ở cuối câu.
            2. Không dùng kèm từ nghi vấn khác.

            > Ví dụ: **你好吗？** (nǐ hǎo ma?) — Bạn khỏe không?

            | Trợ từ | Chức năng |
            |---|---|
            | 吗 | Hỏi có/không |
            | 呢 | Hỏi ngược lại |

            ```
            Chủ ngữ + Vị ngữ + 吗？
            ```

            ---
        """.trimIndent()

        val blocks = parseChatMarkdown(sample)
        assertTrue(blocks[0] is ChatBlock.Heading)
        assertEquals("Cách dùng 吗 và 呢", (blocks[0] as ChatBlock.Heading).text)
        assertTrue(blocks[1] is ChatBlock.Paragraph)
        assertTrue(blocks[2] is ChatBlock.BulletItem)
        assertTrue(blocks[3] is ChatBlock.BulletItem)
        assertTrue(blocks[4] is ChatBlock.NumberedItem)
        assertEquals("1", (blocks[4] as ChatBlock.NumberedItem).number)
        assertTrue(blocks[5] is ChatBlock.NumberedItem)
        assertTrue(blocks[6] is ChatBlock.Quote)
        assertTrue(blocks[7] is ChatBlock.Table)
        val table = blocks[7] as ChatBlock.Table
        assertEquals(listOf("Trợ từ", "Chức năng"), table.headers)
        assertEquals(2, table.rows.size)
        assertTrue(blocks[8] is ChatBlock.CodeBlock)
        assertTrue(blocks[9] is ChatBlock.Divider)
    }

    @Test
    fun inlineMarkdownStripsSyntaxTokensAndAppliesSpans() {
        val rendered = buildInlineMarkdown(
            text = "**你好** (*nǐ hǎo*) và `S + V + O`",
            boldColor = Color.Black,
            codeBg = Color.LightGray,
            codeColor = Color.Blue,
        )
        assertFalse(rendered.text.contains("**"))
        assertFalse(rendered.text.contains("`"))
        assertTrue(rendered.text.contains("你好"))
        assertTrue(rendered.text.contains("nǐ hǎo"))
        assertTrue(rendered.text.contains("S + V + O"))
        assertTrue(rendered.spanStyles.isNotEmpty())
    }

    @Test
    fun formatMessageTimeParsesIsoAndRejectsInvalid() {
        assertNotNull(formatMessageTime("2026-12-01T04:15:00Z"))
        assertNull(formatMessageTime("not-a-timestamp"))
        assertNull(formatMessageTime(null))
    }
}
