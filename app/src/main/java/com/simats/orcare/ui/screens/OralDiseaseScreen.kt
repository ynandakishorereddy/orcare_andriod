package com.simats.orcare.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.orcare.data.Disease
import com.simats.orcare.data.DiseaseRepository
import com.simats.orcare.ui.components.*
import com.simats.orcare.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OralDiseaseScreen(
    navController: NavController,
    viewModel: com.simats.orcare.ui.viewmodel.ContentViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val strings = LocalORCareStrings.current
    val diseasesState by viewModel.diseasesState.collectAsState()

    LaunchedEffect(Unit) {
        if (diseasesState is com.simats.orcare.ui.viewmodel.ContentState.Idle) {
            viewModel.fetchDiseases()
        }
    }

    GradientBackground {
        Scaffold(
            topBar = {
                ORCareTopAppBar(
                    title = strings.oralDiseases,
                    onBackClick = { navController.popBackStack() }
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                when (val state = diseasesState) {
                    is com.simats.orcare.ui.viewmodel.ContentState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = PrimaryOrange,
                                    modifier = Modifier.size(48.dp),
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "Loading diseases…",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                )
                            }
                        }
                    }

                    is com.simats.orcare.ui.viewmodel.ContentState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ORCareGlassCard(shape = RoundedCornerShape(24.dp)) {
                                Column(
                                    modifier = Modifier.padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "⚠️",
                                        fontSize = 48.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = state.message,
                                        color = ErrorRed,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(24.dp))
                                    ORCareButton(text = "Retry", onClick = { viewModel.fetchDiseases() })
                                }
                            }
                        }
                    }

                    is com.simats.orcare.ui.viewmodel.ContentState.Success<List<Disease>> -> {
                        val diseases = state.data
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = 12.dp, start = 12.dp, end = 12.dp, bottom = 100.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Header section
                            item(span = { GridItemSpan(2) }) {
                                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                                    Text(
                                        text = strings.commonOralConditions,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextPrimary,
                                            letterSpacing = (-0.5).sp
                                        )
                                    )
                                    Text(
                                        text = strings.oralDiseaseSubtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSecondary,
                                            lineHeight = 16.sp
                                        )
                                    )
                                }
                            }

                            items(diseases) { disease ->
                                AnimatedDiseaseCard(
                                    disease = disease,
                                    onClick = { navController.navigate("disease_detail/${disease.id}") }
                                )
                            }
                        }
                    }

                    else -> {}
                }
            }
        }
    }
}

// Stats banner sections removed

// ─────────────────────────────────────────────────────────
//  Animated Disease Card — with BIGGER icons
// ─────────────────────────────────────────────────────────
@Composable
fun AnimatedDiseaseCard(disease: Disease, onClick: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { 30 }) + fadeIn(tween(350))
    ) {
        DiseaseCard(disease = disease, onClick = onClick)
    }
}

@Composable
fun DiseaseCard(disease: Disease, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.9f),
        tonalElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        Brush.linearGradient(listOf(PrimaryOrange.copy(alpha = 0.1f), PrimaryOrange.copy(alpha = 0.05f))),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = disease.icon,
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = disease.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                ),
                maxLines = 2,
                minLines = 2
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = PrimaryOrange.copy(alpha = 0.1f),
            ) {
                Text(
                    text = "Learn More",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PrimaryOrange,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}
