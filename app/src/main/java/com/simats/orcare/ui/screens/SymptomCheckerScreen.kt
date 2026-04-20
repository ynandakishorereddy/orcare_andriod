package com.simats.orcare.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.orcare.data.Symptom
import com.simats.orcare.data.SymptomRepository
import com.simats.orcare.ui.components.*
import com.simats.orcare.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomCheckerScreen(navController: NavController) {
    var isVisible by remember { mutableStateOf(false) }
    var selectedSymptom by remember { mutableStateOf<Symptom?>(null) }
    val strings = LocalORCareStrings.current
    
    val symptoms = remember {
        SymptomRepository.symptomsList.filter { it.title.lowercase() != "reminders" }
    }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                AnimatedContent(
                    targetState = selectedSymptom,
                    transitionSpec = {
                        if (targetState != null) {
                            slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                        } else {
                            slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                        }
                    },
                    label = "SymptomContentTransition"
                ) { symptom ->
                    if (symptom == null) {
                        SymptomGrid(
                            onBack = { navController.popBackStack() },
                            symptoms = symptoms,
                            isVisible = isVisible,
                            onSymptomSelect = { selectedSymptom = it }
                        )
                    } else {
                        SymptomDetailsView(
                            symptom = symptom,
                            onBack = { selectedSymptom = null },
                            onAskAI = {
                                navController.navigate("chatbot/${symptom.title}")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SymptomGrid(
    onBack: () -> Unit,
    symptoms: List<Symptom>,
    isVisible: Boolean,
    onSymptomSelect: (Symptom) -> Unit
) {
    val strings = LocalORCareStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        IconButton(
            onClick = onBack,
            modifier = Modifier.offset(x = (-12).dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = strings.complaintChecker,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                letterSpacing = (-0.5).sp
            )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = strings.checkDentalComplaints,
            style = MaterialTheme.typography.titleMedium.copy(
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = strings.selectSymptomDesc,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextSecondary,
                lineHeight = 20.sp,
                letterSpacing = 0.2.sp
            )
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            itemsIndexed(symptoms) { index, symptom ->
                var itemVisible by remember { mutableStateOf(false) }
                LaunchedEffect(isVisible) {
                    if (isVisible) {
                        delay(index * 50L)
                        itemVisible = true
                    }
                }
                
                AnimatedVisibility(
                    visible = itemVisible,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { 20 })
                ) {
                    CompactSymptomCard(symptom) {
                        onSymptomSelect(symptom)
                    }
                }
            }
        }
    }
}

@Composable
private fun SymptomDetailsView(
    symptom: Symptom,
    onBack: () -> Unit,
    onAskAI: () -> Unit
) {
    val detail = SymptomRepository.symptomDetailsMap[symptom.title.lowercase()]
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.offset(x = (-12).dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        detail?.let { d ->
            // Hero section
            ORCareGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(symptom.color.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = d.icon, fontSize = 32.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = symptom.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Information Content
            InfoSection(title = "Clinical Insight", content = d.whatIsHappening, icon = Icons.Rounded.Info, containerColor = LightMint)
            InfoSection(title = "Common Causes", items = d.possibleReasons, icon = Icons.Rounded.Warning, containerColor = Color(0xFFFFF7ED))
            InfoSection(title = "Recommended Actions", items = d.whatToDo, icon = Icons.Rounded.CheckCircle, containerColor = Color(0xFFF0FDF4))

            Spacer(modifier = Modifier.height(32.dp))

            // Ask AI Button
            ORCareButton(
                text = "Ask AI for more information →",
                onClick = onAskAI,
                icon = Icons.Rounded.AutoAwesome,
                containerColor = PrimaryOrange,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        } ?: run {
            Text("Information not available for this symptom.")
        }
    }
}

@Composable
private fun InfoSection(
    title: String,
    content: String? = null,
    items: List<String>? = null,
    icon: ImageVector,
    containerColor: Color
) {
    ORCareGlassCard(
        modifier = Modifier.padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = containerColor,
                    shape = CircleShape,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = icon, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        content?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary,
                    lineHeight = 22.sp
                ),
                modifier = Modifier.padding(start = 28.dp)
            )
        }
        items?.let {
            it.forEach { item ->
                Row(
                    modifier = Modifier.padding(start = 28.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(text = "• ", style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryOrange))
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            lineHeight = 20.sp
                        )
                    )
                }
            }
        }
    }
    }
}
