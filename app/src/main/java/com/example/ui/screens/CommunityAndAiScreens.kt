package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatThreadEntity
import com.example.domain.HubStrings
import com.example.ui.AiChatBubble
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun CommunityAndAiScreen(
    isDark: Boolean,
    strings: HubStrings,
    isPremiumOrAdmin: Boolean,
    subTab: String,
    aiMessages: List<AiChatBubble>,
    isAiLoading: Boolean,
    chatThreads: List<ChatThreadEntity>,
    chatMessages: List<ChatMessageEntity>,
    activeThreadId: Int?,
    onSelectSubTab: (String) -> Unit,
    onSendAiPrompt: (String) -> Unit,
    onOpenThread: (Int) -> Unit,
    onCloseThread: () -> Unit,
    onSendChatMessage: (ChatThreadEntity, String) -> Unit,
    onTogglePinMessage: (ChatMessageEntity) -> Unit,
    onReportMessage: (ChatMessageEntity) -> Unit,
    onToggleBlockThread: (ChatThreadEntity) -> Unit,
    onUpgradeClick: () -> Unit
) {
    val activeThread = remember(chatThreads, activeThreadId) {
        chatThreads.find { it.id == activeThreadId }
    }

    if (activeThread != null) {
        BackHandler { onCloseThread() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
    ) {
        if (activeThread == null) {
            val subTabs = listOf(
                "AI_TUTOR" to "AI Tutor",
                "CHATS" to "Chats",
                "TEACHERS" to "Teachers",
                "GROUPS" to "Groups",
                "CHANNELS" to "Channels"
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(subTabs) { (key, label) ->
                    FilterChip(
                        selected = subTab == key,
                        onClick = { onSelectSubTab(key) },
                        label = { Text(label) },
                        leadingIcon = if (key == "AI_TUTOR") {
                            { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier.testTag("community_tab_${key.lowercase()}")
                    )
                }
            }
        }

        if (!isPremiumOrAdmin) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                PremiumGateCard(
                    title = if (subTab == "AI_TUTOR") "AI Study Tutor Locked" else "Messaging, Groups & Channels Locked",
                    strings = strings,
                    isDark = isDark,
                    onUpgradeClick = onUpgradeClick
                )
            }
            return
        }

        if (activeThread != null) {
            val threadMsgs = remember(chatMessages, activeThread.id) {
                chatMessages.filter { it.threadId == activeThread.id }
            }
            ActiveChatThreadView(
                isDark = isDark,
                thread = activeThread,
                messages = threadMsgs,
                onBack = onCloseThread,
                onSendMessage = { text -> onSendChatMessage(activeThread, text) },
                onTogglePin = onTogglePinMessage,
                onReport = onReportMessage,
                onToggleBlock = { onToggleBlockThread(activeThread) }
            )
        } else if (subTab == "AI_TUTOR") {
            AiStudyTutorPane(
                isDark = isDark,
                messages = aiMessages,
                isLoading = isAiLoading,
                onSendPrompt = onSendAiPrompt
            )
        } else {
            val filteredThreads = remember(chatThreads, subTab) {
                when (subTab) {
                    "TEACHERS" -> chatThreads.filter { it.category == "TEACHER" }
                    "GROUPS" -> chatThreads.filter { it.category == "GROUP" }
                    "CHANNELS" -> chatThreads.filter { it.category == "CHANNEL" }
                    else -> chatThreads.filter { it.category == "SAVED" || it.category == "CONTACT" || it.category == "TEACHER" }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredThreads, key = { it.id }) { thread ->
                    val avatarColor = parseHexColor(thread.avatarColorHex)
                    GlassCard(
                        isDark = isDark,
                        onClick = { onOpenThread(thread.id) },
                        modifier = Modifier.fillMaxWidth().testTag("chat_thread_${thread.id}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(avatarColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(thread.avatarInitials, fontWeight = FontWeight.Bold, color = avatarColor)
                                }
                                if (thread.isOnline) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(HubEmerald)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        thread.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (thread.category == "TEACHER") {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.Rounded.Verified, contentDescription = "Verified Teacher", tint = HubEmerald, modifier = Modifier.size(15.dp))
                                    }
                                    if (thread.isBlocked) {
                                        Spacer(Modifier.width(6.dp))
                                        StatusPillBadge("Blocked", HubCoralPink)
                                    }
                                }
                                Text(
                                    thread.lastMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(thread.lastMessageTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (thread.unreadCount > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${thread.unreadCount}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiStudyTutorPane(
    isDark: Boolean,
    messages: List<AiChatBubble>,
    isLoading: Boolean,
    onSendPrompt: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val quickPrompts = listOf(
        "Explain Supremum & Infimum in Math 1011",
        "Difference between Valid and Sound arguments",
        "Explain Ethiopian University GPA formula"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                SuggestionChip(
                    onClick = { onSendPrompt(prompt) },
                    label = { Text(prompt, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { bubble ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (bubble.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (bubble.isUser) MaterialTheme.colorScheme.primary else if (isDark) HubDarkCardGlass else HubLightCardGlass,
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (!bubble.isUser) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = HubViolet, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Student Hub AI Tutor", style = MaterialTheme.typography.labelSmall, color = HubViolet, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(
                                text = bubble.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (bubble.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("AI Tutor is thinking...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Prompt Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask any Math, Physics, Logic, or exam question...") },
                shape = RoundedCornerShape(22.dp),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("ai_tutor_input")
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (input.isNotBlank() && !isLoading) {
                        onSendPrompt(input)
                        input = ""
                    }
                },
                modifier = Modifier
                    .testTag("ai_tutor_send_btn")
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send to AI Tutor", tint = Color.White)
            }
        }
    }
}

@Composable
private fun ActiveChatThreadView(
    isDark: Boolean,
    thread: ChatThreadEntity,
    messages: List<ChatMessageEntity>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onTogglePin: (ChatMessageEntity) -> Unit,
    onReport: (ChatMessageEntity) -> Unit,
    onToggleBlock: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    val pinned = messages.lastOrNull { it.isPinned }

    Column(modifier = Modifier.fillMaxSize()) {
        // Thread Header
        GlassCard(
            isDark = isDark,
            shape = RoundedCornerShape(0.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("chat_thread_back_btn")) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back to threads")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(thread.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(thread.roleOrMembersLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onToggleBlock) {
                    Text(if (thread.isBlocked) "Unblock" else "Block", color = HubCoralPink)
                }
            }
            if (pinned != null) {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = pinned.messageText,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isFromMe) MaterialTheme.colorScheme.primary else if (isDark) HubDarkCardGlass else HubLightCardGlass,
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    msg.senderName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (msg.isFromMe) Color(0xFFDBEAFE) else MaterialTheme.colorScheme.primary
                                )
                                if (msg.isTeacherBadge) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Verified, contentDescription = "Teacher", tint = HubEmerald, modifier = Modifier.size(13.dp))
                                }
                                Spacer(Modifier.weight(1f))
                                Text(
                                    msg.timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.isFromMe) Color(0xFFDBEAFE) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                msg.messageText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (msg.isPinned) "Unpin" else "Pin",
                                    fontSize = 11.sp,
                                    color = if (msg.isFromMe) Color(0xFFBAE6FD) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable { onTogglePin(msg) }
                                )
                                if (!msg.isFromMe) {
                                    Text(
                                        text = if (msg.isReported) "Reported" else "Report",
                                        fontSize = 11.sp,
                                        color = HubCoralPink,
                                        modifier = Modifier.clickable { onReport(msg) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (thread.isBlocked) {
            Text(
                "You blocked this contact. Unblock above to send messages.",
                color = HubCoralPink,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = { Text("Message ${thread.title}...") },
                    shape = RoundedCornerShape(22.dp),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("chat_message_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (messageInput.isNotBlank()) {
                            onSendMessage(messageInput)
                            messageInput = ""
                        }
                    },
                    modifier = Modifier
                        .testTag("chat_send_btn")
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = Color.White)
                }
            }
        }
    }
}
