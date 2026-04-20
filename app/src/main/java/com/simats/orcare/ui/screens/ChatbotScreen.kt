package com.simats.orcare.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.simats.orcare.data.ChatMessage
import com.simats.orcare.ui.components.*
import com.simats.orcare.ui.theme.*
import com.simats.orcare.ui.viewmodel.ChatbotViewModel

// ─────────────────────────────────────────────────────────
//  Data model for quick suggestion chips
// ─────────────────────────────────────────────────────────
private data class SuggestionChip(val emoji: String, val text: String)

private val chatSuggestions = listOf(
    SuggestionChip("🦷", "Why are my gums bleeding?"),
    SuggestionChip("😮‍💨", "What causes bad breath?"),
    SuggestionChip("⚡", "Sensitive teeth remedies?"),
    SuggestionChip("🤕", "How to soothe a toothache?"),
    SuggestionChip("🫧", "Best brushing technique?"),
    SuggestionChip("🍬", "Foods bad for teeth?")
)

// ─────────────────────────────────────────────────────────
//  Main Chatbot Screen
// ─────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(navController: NavController, symptomName: String? = null) {
    val viewModel: ChatbotViewModel = viewModel()
    val messages by viewModel.messages.collectAsState()
    val generatingMessage by viewModel.generatingMessage.collectAsState()

    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-scroll to latest message
    LaunchedEffect(messages.size, generatingMessage) {
        if (messages.isNotEmpty()) {
            val target = messages.size + (if (generatingMessage != null) 1 else 0) - 1
            listState.animateScrollToItem(target)
        }
    }

    var initialMessageSent by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(symptomName) {
        // "Start" is the default route value when opened from bottom nav — not a real symptom
        val validSymptom = symptomName?.takeIf { it.isNotBlank() && it != "Start" && it != "null" }
        if (validSymptom != null && !initialMessageSent) {
            viewModel.sendSymptomQuery(validSymptom)
            initialMessageSent = true
        }
    }

    val isKeyboardOpen = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp

    GradientBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                ChatHeader(onBackClick = { navController.popBackStack() })
            },
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .padding(bottom = if (isKeyboardOpen) 0.dp else 88.dp)
                ) {
                    SimpleChatInputBar(
                        text = messageText,
                        onTextChange = { messageText = it },
                        onSend = {
                            if (messageText.isNotBlank()) {
                                viewModel.sendMessage(messageText.trim())
                                messageText = ""
                                keyboardController?.hide()
                            }
                        }
                    )
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                AnimatedContent(
                    targetState = messages.isEmpty() && generatingMessage == null,
                    transitionSpec = {
                        fadeIn(tween(400, easing = EaseOut)) togetherWith fadeOut(tween(300))
                    },
                    label = "chatContent"
                ) { isEmpty ->
                    if (isEmpty) {
                        ChatEmptyState()
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp), 
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(messages, key = { it.timestamp }) { message ->
                                AnimatedChatBubble(message)
                            }
                            if (generatingMessage != null) {
                                item { TypingIndicatorBubble() }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatHeader(onBackClick: () -> Unit) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth().statusBarsPadding(),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary)
            }
            
            Spacer(modifier = Modifier.width(4.dp))
            
            Column {
                Text(
                    text = "ORCare AI",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "Online",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun SimpleChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Text Input Pill
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
        ) {
            androidx.compose.foundation.text.BasicTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = TextPrimary,
                    fontSize = 16.sp
                ),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(PrimaryOrange),
                decorationBox = { innerTextField ->
                    if (text.isEmpty()) {
                        Text(
                            text = "Type a message...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondary.copy(alpha = 0.5f)
                            )
                        )
                    }
                    innerTextField()
                }
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Circular Send Button
        Surface(
            modifier = Modifier.size(52.dp),
            shape = CircleShape,
            color = if (text.isNotBlank()) Color(0xFF1F2937) else Color(0xFFF3F4F6),
            shadowElevation = 6.dp,
            onClick = onSend,
            enabled = text.isNotBlank()
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = if (text.isNotBlank()) Color.White else TextSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────
//  Empty / Welcome State
// ─────────────────────────────────────────────────────────
@Composable
fun ChatEmptyState() {
    // Intentionally empty as per user request to have an "empty screen" initially
    Box(modifier = Modifier.fillMaxSize())
}

@Composable
private fun SuggestionChipItem(
    chip: SuggestionChip,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(1.dp, GrayBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(chip.emoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = chip.text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                ),
                maxLines = 2
            )
        }
    }
}

// ─────────────────────────────────────────────────────────
//  Animated Chat Bubble (with slide-in)
// ─────────────────────────────────────────────────────────
@Composable
fun AnimatedChatBubble(message: ChatMessage) {
    val isUser = message.isFromUser
    AnimatedVisibility(
        visible = true,
        enter = slideInVertically(initialOffsetY = { 40 }) + fadeIn(tween(300))
    ) {
        ChatBubble(message = message, isUser = isUser)
    }
}

// ─────────────────────────────────────────────────────────
//  Chat Bubble
// ─────────────────────────────────────────────────────────
@Composable
fun ChatBubble(message: ChatMessage, isUser: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        // AI avatar
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .shadow(4.dp, CircleShape)
                    .background(
                        Brush.linearGradient(listOf(PrimaryOrange, SecondaryOrange)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = "AI",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            // Bubble
            Surface(
                shape = if (isUser)
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 24.dp, bottomEnd = 2.dp)
                else
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 2.dp, bottomEnd = 24.dp),
                color = Color.Transparent,
                shadowElevation = if (isUser) 12.dp else 4.dp,
                tonalElevation = 0.dp
            ) {
                Box(
                    modifier = Modifier.background(
                        if (isUser)
                            Brush.linearGradient(listOf(PrimaryOrange, Color(0xFFFF5722)))
                        else
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.95f), Color(0xFFF1F5F9)))
                    ).border(
                        width = 1.dp,
                        color = if (isUser) Color.White.copy(alpha = 0.2f) else GrayBorder.copy(alpha = 0.5f),
                        shape = if (isUser)
                            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 24.dp, bottomEnd = 2.dp)
                        else
                            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 2.dp, bottomEnd = 24.dp)
                    )
                ) {
                    // Parse **bold** markdown
                    val annotated = buildAnnotatedString {
                        val parts = message.text.split("**")
                        parts.forEachIndexed { i, part ->
                            if (i % 2 == 1) {
                                withStyle(
                                    androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.ExtraBold)
                                ) { append(part) }
                            } else {
                                append(part)
                            }
                        }
                    }
                    Text(
                        text = annotated,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isUser) Color.White else TextPrimary,
                            lineHeight = 22.sp,
                            fontWeight = if (isUser) FontWeight.SemiBold else FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Label
            if (!isUser) {
                Text(
                    "ORCare Assistant",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    ),
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }

        // User spacer
        if (isUser) {
            Spacer(modifier = Modifier.width(4.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────
//  Typing Indicator (3 animated dots)
// ─────────────────────────────────────────────────────────
@Composable
fun TypingIndicatorBubble() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .shadow(4.dp, CircleShape)
                .background(
                    Brush.linearGradient(listOf(PrimaryOrange, SecondaryOrange)),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SmartToy,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            shape = RoundedCornerShape(topStart = 5.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    BouncingDot(delayMs = index * 150)
                }
            }
        }
    }
}

@Composable
private fun BouncingDot(delayMs: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "dot_$delayMs")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(450, delayMillis = delayMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotY_$delayMs"
    )
    Box(
        modifier = Modifier
            .offset(y = offsetY.dp)
            .size(8.dp)
            .background(PrimaryOrange.copy(alpha = 0.7f), CircleShape)
    )
}
