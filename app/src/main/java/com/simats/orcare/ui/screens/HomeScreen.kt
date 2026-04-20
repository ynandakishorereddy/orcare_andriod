package com.simats.orcare.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.simats.orcare.data.UserPreferences
import com.simats.orcare.ui.components.*
import com.simats.orcare.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(navController: NavController) {
    val strings = LocalORCareStrings.current
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    
    val userName by userPreferences.userName.collectAsState(initial = "User")
    val userImageUri by userPreferences.profileImageUri.collectAsState(initial = null)
    val selectedImageIndex by userPreferences.profileImageIndex.collectAsState(initial = 0)

    val profileImages = listOf(
        Icons.Rounded.Person,
        Icons.Rounded.Face,
        Icons.Rounded.AccountCircle,
        Icons.Rounded.EmojiPeople,
        Icons.Rounded.SentimentSatisfied
    )

    var showContent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { 
        delay(100)
        showContent = true 
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxSize()
        ) { paddingValues ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(
                    top = 16.dp, 
                    bottom = paddingValues.calculateBottomPadding() + 80.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Section
                item(span = { GridItemSpan(2) }) {
                    AnimatedVisibility(
                        visible = showContent,
                        enter = slideInVertically(initialOffsetY = { -40 }) + fadeIn()
                    ) {
                        HeaderSection(
                            userName = userName,
                            greeting = strings.hello,
                            subtitle = strings.homeQuestion,
                            userImageUri = userImageUri,
                            profileIcon = profileImages.getOrElse(selectedImageIndex) { Icons.Rounded.Person },
                            onProfileClick = { navController.navigate("profile") }
                        )
                    }
                }

                // AI Health Assistant Banner
                item(span = { GridItemSpan(2) }) {
                    AnimatedVisibility(
                        visible = showContent,
                        enter = slideInVertically(initialOffsetY = { 40 }) + fadeIn(tween(delayMillis = 100))
                    ) {
                        AIAssistantBanner(
                            title = "AI Health Assistant",
                            subtitle = "Your personal oral care expert",
                            onClick = { navController.navigate("chatbot/Start") }
                        )
                    }
                }

                // Quick Actions Container (2x2 Grid)
                item(span = { GridItemSpan(2) }) {
                    AnimatedVisibility(
                        visible = showContent,
                        enter = slideInVertically(initialOffsetY = { 40 }) + fadeIn(tween(delayMillis = 200))
                    ) {
                        Column {
                            SectionTitle(strings.quickActions)
                            QuickActionsContainer(navController, strings)
                        }
                    }
                }

                // Common Symptoms Section Title
                item(span = { GridItemSpan(2) }) {
                    AnimatedVisibility(
                        visible = showContent,
                        enter = slideInVertically(initialOffsetY = { 40 }) + fadeIn(tween(delayMillis = 300))
                    ) {
                        SectionTitle(strings.commonSymptoms)
                    }
                }

                // Symptom Grid Items (Span 1 each - Horizontal Layout)
                val symptoms = listOf(
                    SymptomData("Tooth Pain", Icons.Rounded.MoodBad, "Tooth Pain", Color(0xFFE0E7FF)),
                    SymptomData("Bleeding", Icons.Rounded.WaterDrop, "Bleeding Gums", Color(0xFFFEF3C7)),
                    SymptomData("Bad Breath", Icons.Rounded.Air, "Bad Breath", Color(0xFFDCFCE7)),
                    SymptomData("Sensitivity", Icons.Rounded.Bolt, "Sensitivity", Color(0xFFFEE2E2))
                )

                items(symptoms.size) { index ->
                    val symptom = symptoms[index]
                    AnimatedVisibility(
                        visible = showContent,
                        enter = fadeIn(tween(delayMillis = 350 + (index * 50)))
                    ) {
                        HorizontalSymptomItem(
                            title = symptom.title,
                            icon = symptom.icon,
                            color = symptom.color,
                            onClick = { navController.navigate("chatbot/${symptom.query}") }
                        )
                    }
                }

                // Tip of the Day
                item(span = { GridItemSpan(2) }) {
                    AnimatedVisibility(
                        visible = showContent,
                        enter = slideInVertically(initialOffsetY = { 40 }) + fadeIn(tween(delayMillis = 500))
                    ) {
                        Column {
                            SectionTitle(strings.dailyBrushingTip)
                            
                            val dailyTips = com.simats.orcare.data.TipRepository.dailyBrushingTips.take(3)
                            val pagerState = rememberPagerState(pageCount = { dailyTips.size })

                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp),
                                pageSpacing = 16.dp
                            ) { page ->
                                TipOfTheDayCard(dailyTips[page])
                            }
                        }
                    }
                }

                // Bottom padding spacer
                item(span = { GridItemSpan(2) }) {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    userName: String,
    greeting: String,
    subtitle: String,
    userImageUri: Any?,
    profileIcon: ImageVector,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$greeting,",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = userName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = (-1).sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        ORCareGlassCard(
            modifier = Modifier
                .size(52.dp)
                .clickable { onProfileClick() },
            shape = CircleShape,
            elevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                if (userImageUri != null) {
                    AsyncImage(
                        model = userImageUri,
                        contentDescription = "Profile",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = profileIcon,
                        contentDescription = "Profile",
                        tint = PrimaryOrange,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AIAssistantBanner(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(PrimaryOrange.copy(alpha = 0.95f), Color(0xFFFF855F))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(
                        text = "NEW",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    )
                )
                
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold
                    )
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "Consult ORCare AI for expert dental guidance in seconds.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
            
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.15f),
                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = 24.dp)
            )
        }
    }
}

@Composable
private fun WideActionCard(
    icon: ImageVector,
    label: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    ORCareGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun QuickActionsContainer(navController: NavController, strings: com.simats.orcare.ui.theme.ORCareStrings) {
    ORCareGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        containerColor = Color.White.copy(alpha = 0.95f),
        elevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                QuickActionGridItem(
                    icon = Icons.Default.Search,
                    label = strings.complaintChecker,
                    color = Color(0xFFE0E7FF),
                    iconColor = Color(0xFF4338CA),
                    onClick = { navController.navigate("symptom_checker") },
                    modifier = Modifier.weight(1f)
                )
                QuickActionGridItem(
                    icon = Icons.Default.School,
                    label = strings.learningCenter,
                    color = Color(0xFFFEF3C7),
                    iconColor = Color(0xFFD97706),
                    onClick = { navController.navigate("learning_center") },
                    modifier = Modifier.weight(1f)
                )
                QuickActionGridItem(
                    icon = Icons.Default.Lightbulb,
                    label = strings.dailyTips,
                    color = Color(0xFFF1F5F9),
                    iconColor = Color(0xFF475569),
                    onClick = { navController.navigate("daily_tips") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickActionGridItem(
    icon: ImageVector,
    label: String,
    color: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(color, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                fontSize = 13.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HorizontalSymptomItem(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    ORCareGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        containerColor = color.copy(alpha = 0.6f),
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.9f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            )
        }
    }
}

private data class SymptomData(
    val title: String,
    val icon: ImageVector,
    val query: String,
    val color: Color
)

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            letterSpacing = (-0.5).sp
        ),
        modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
    )
}
