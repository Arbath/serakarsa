package com.teknohole.serakarsa.feature.aichat.presentation.aichat.components

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import com.teknohole.serakarsa.feature.aichat.domain.model.Approval
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.ApprovalCard
import org.junit.Assert.assertEquals
import com.teknohole.serakarsa.core.designsystem.theme.SerakarsaTheme
import com.teknohole.serakarsa.feature.aichat.domain.model.ChatMessage
import com.teknohole.serakarsa.feature.aichat.presentation.aichat.ChatBubbleUiItem
import org.junit.Rule
import org.junit.Test

class AiChatListContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun newApprovalDoesNotPullReaderAwayFromHistory() {
        val history = (1..40).map {
            ChatBubbleUiItem(ChatMessage("m$it", "Pesan $it", false, 1000L))
        }
        val approvals = mutableStateOf(emptyList<ApprovalCard>())
        composeTestRule.setContent {
            SerakarsaTheme {
                AiChatListContent(isHistoryLoaded = true, chatMessages = history, approvals = approvals.value)
            }
        }
        composeTestRule.onNodeWithTag("ai_chat_lazy_column").performScrollToIndex(0)
        composeTestRule.onNodeWithText("Pesan 1").assertIsDisplayed()
        composeTestRule.runOnIdle {
            approvals.value = listOf(ApprovalCard(Approval("a", "m40", "relay", "R1", emptyList(), null)))
        }
        composeTestRule.onNodeWithText("Pesan 1").assertIsDisplayed()
    }

    @Test
    fun approvalStaysVisibleAfterAnswerGrows() {
        val text = mutableStateOf("Jadwal penyiraman")
        val card = ApprovalCard(Approval("a", "m", "relay", "Jadwal R1", emptyList(), null))
        val decisions = mutableListOf<Pair<String, Boolean>>()
        composeTestRule.setContent {
            SerakarsaTheme {
                AiChatListContent(
                    isHistoryLoaded = true,
                    chatMessages = listOf(ChatBubbleUiItem(ChatMessage("m", text.value, false, 1000L))),
                    approvals = listOf(card),
                    onDecision = { id, approved -> decisions.add(id to approved) }
                )
            }
        }
        composeTestRule.runOnIdle { text.value = "Panduan penyiraman\n".repeat(80) }
        composeTestRule.onNodeWithText("Setujui & Jalankan").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("Tolak").assertIsDisplayed().performClick()
        composeTestRule.runOnIdle {
            assertEquals(listOf("a" to true, "a" to false), decisions)
        }
    }

    @Test
    fun aiChatList_autoScrollToLatestMessagesOnInitialLoad() {
        val mdMessages =
            "Semua relay di device **Greenhouse** saat ini dalam keadaan **OFF** (mati):\n\n| Relay ID | Nama | Status |\n|---|---|---|\n| R1 | Relay | 🔴 OFF |\n| R2 | Relay | 🔴 OFF |\n| R3 | Relay | 🔴 OFF |\n| R4 | Relay | 🔴 OFF |\n| R5 | Relay | 🔴 OFF |\n| R6 | Relay | 🔴 OFF |\n| R7 | Relay | 🔴 OFF |\n| R8 | Relay | 🔴 OFF |\n\nTotal ada **8 relay**, dan tidak ada yang aktif sekarang.\n\nMau saya nyalakan salah satu/sekelompok relay sekarang, atau cek jadwal penyiraman yang sudah terpasang? 😊"

        val dummyMessages = (1..100).map { index ->
            ChatBubbleUiItem(
                message = ChatMessage(
                    id = "id_$index",
                    text = "$index $mdMessages",
                    isUser = index % 2 == 0,
                    timestamp = System.currentTimeMillis()
                )
            )
        }

        composeTestRule.setContent {
            SerakarsaTheme {
                AiChatListContent(
                    chatMessages = dummyMessages,
                    isHistoryLoaded = true
                )
            }
        }

        composeTestRule.mainClock.advanceTimeBy(100)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("100 $mdMessages").assertIsDisplayed()
    }

    @Test
    fun aiChatList_autoScrollWhenNewStreamingTokenAppears() {
        val textMd =
            "Semua relay di device **Greenhouse** saat ini dalam keadaan **OFF** (mati):\n\n| Relay ID | Nama | Status |\n|---|---|---|\n| R1 | Relay | 🔴 OFF |\n| R2 | Relay | 🔴 OFF |\n| R3 | Relay | 🔴 OFF |\n| R4 | Relay | 🔴 OFF |\n| R5 | Relay | 🔴 OFF |\n| R6 | Relay | 🔴 OFF |\n| R7 | Relay | 🔴 OFF |\n| R8 | Relay | 🔴 OFF |\n\nTotal ada **8 relay**, dan tidak ada yang aktif sekarang.\n\nMau saya nyalakan salah satu/sekelompok relay sekarang, atau cek jadwal penyiraman yang sudah terpasang? 😊"
        val initialMessages = (1..100).map { index ->
            ChatBubbleUiItem(
                message = ChatMessage(
                    id = "id_$index",
                    text = textMd,
                    isUser = index % 2 == 0,
                    timestamp = 1000L + index
                ),
            )
        }
        val chatState = mutableStateOf<List<ChatBubbleUiItem>>(initialMessages)

        composeTestRule.setContent {
            SerakarsaTheme {
                AiChatListContent(
                    chatMessages = chatState.value,
                    isHistoryLoaded = true
                )
            }
        }

        composeTestRule.mainClock.advanceTimeBy(200)
        composeTestRule.waitForIdle()

        val streamingAiItem = ChatBubbleUiItem(
            message = ChatMessage(
                "id_101",
                text = "Sedang memproses...",
                isUser = false,
                timestamp = 3000L
            ),
            isTyping = true
        )

        composeTestRule.runOnIdle {
            chatState.value += streamingAiItem
        }

        composeTestRule.mainClock.advanceTimeBy(200)
        composeTestRule.waitForIdle()


        composeTestRule.onNodeWithText("Sedang memproses...").assertIsDisplayed()

        val updatedStreamingItem = streamingAiItem.copy(
            message = streamingAiItem.message.copy(
                text = "Sedang memproses... Saat ini Anda punya **1 perangkat**:\n\n| Nama Device | Device ID |\n|---|---|\n| \uD83C\uDF31 Greenhouse | `01a190a6-8f90-7e7b-8af1-22f46f0c4d82` |\n\nMau saya cek apa lagi di device Greenhouse ini — sensor (suhu/kelembapan), relay, atau jadwal penyiraman yang aktif? \uD83D\uDE0A"
            )
        )

        composeTestRule.runOnIdle {
            val currentList = chatState.value.toMutableList()
            currentList[currentList.lastIndex] = updatedStreamingItem
            chatState.value = currentList
        }

        composeTestRule.mainClock.advanceTimeBy(200)
        composeTestRule.waitForIdle()

        // Markdown is rendered as separate blocks. The last paragraph must be visible.
        composeTestRule.onNodeWithText("atau jadwal penyiraman yang aktif?", substring = true)
            .assertIsDisplayed()
    }
}
