package com.simats.orcare.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.clickable
import androidx.navigation.NavController
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import com.simats.orcare.R
import com.simats.orcare.ui.theme.*
import com.simats.orcare.data.Symptom
import kotlinx.coroutines.delay
import kotlin.random.Random
import androidx.compose.ui.text.style.TextAlign

object MotionTokens {
    const val DurationShort = 200
    const val DurationMedium = 400
    const val DurationLong = 600
    val EaseOut = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EaseInOut = CubicBezierEasing(0.42f, 0.0f, 0.58f, 1.0f)
}

/**
 * A beautiful animated background for authentication and secondary screens.
 */
@Composable
fun AnimatedAuthBackground(
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "Background")
    
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val xOffset1 = (kotlin.math.sin(phase) * 100).dp
        val yOffset1 = (kotlin.math.sin(phase * 0.5f) * 150).dp
        
        val xOffset2 = (kotlin.math.sin(phase * 0.7f) * 120).dp
        val yOffset2 = (kotlin.math.sin(phase * 0.3f) * 180).dp

        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = 250.dp + xOffset1, y = (-100).dp + yOffset1)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(PrimaryOrange.copy(alpha = 0.12f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(350.dp)
                .offset(x = (-150).dp + xOffset2, y = 400.dp + yOffset2)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentMint.copy(alpha = 0.1f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        content()
    }
}

@Composable
fun ORCareLogo(
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    showText: Boolean = true
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp * scale)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.3f), Color.White.copy(alpha = 0.1f))
                    ),
                    RoundedCornerShape(32.dp * scale)
                )
                .border(
                    width = 1.dp * scale,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.5f), Color.White.copy(alpha = 0.2f))
                    ),
                    shape = RoundedCornerShape(32.dp * scale)
                )
                .shadow(
                    elevation = 20.dp * scale,
                    shape = RoundedCornerShape(32.dp * scale),
                    ambientColor = PrimaryOrange.copy(alpha = 0.2f),
                    spotColor = AccentMint.copy(alpha = 0.2f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "ORCare Logo",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp * scale),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }
        
        if (showText) {
            Spacer(modifier = Modifier.height(16.dp * scale))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "OR",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = PrimaryOrange,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "Care",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
            }
            Text(
                text = "Your Oral Care Companion",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )
            )
        }
    }
}

@Composable
fun ORCareGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevation: Dp = 15.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    border: BorderStroke? = null,
    containerColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val combinedModifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    
    Surface(
        modifier = combinedModifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.05f)
            ),
        shape = shape,
        color = containerColor ?: Color.White.copy(alpha = 0.7f),
        border = border ?: BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.4f),
                            Color.White.copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(2.dp)
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun ORCareButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    isSecondary: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val buttonBg = when {
        containerColor != null -> Brush.linearGradient(listOf(containerColor, containerColor))
        isSecondary -> Brush.linearGradient(listOf(AccentMint, Color(0xFF10B981)))
        else -> Brush.linearGradient(listOf(PrimaryOrange, Color(0xFFFFB877)))
    }

    val finalContentColor = contentColor ?: TextWhite

    Surface(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(
                elevation = if (enabled && !isLoading) 8.dp else 0.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = PrimaryOrange.copy(alpha = 0.3f),
                spotColor = PrimaryOrange.copy(alpha = 0.3f)
            )
            .alpha(if (enabled && !isLoading) 1f else 0.6f),
        color = Color.Transparent,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .background(buttonBg)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = finalContentColor,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.5.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = finalContentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = finalContentColor,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedGridBackground() {
    SimplifiedBubbleAnimation()
}

@Composable
fun ORCareScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = Color.Transparent,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        containerColor = containerColor,
        content = content
    )
}

@Composable
fun ORCareTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    imageVector: ImageVector? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = if (imageVector != null) {
            { Icon(imageVector = imageVector, contentDescription = null, tint = PrimaryOrange) }
        } else null,
        trailingIcon = trailingIcon,
        isError = isError,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryOrange,
            unfocusedBorderColor = GrayBorder,
            focusedLabelColor = PrimaryOrange,
            unfocusedLabelColor = TextMuted,
            errorBorderColor = ErrorRed,
            cursorColor = PrimaryOrange,
            focusedContainerColor = SurfaceWhite.copy(alpha = 0.5f),
            unfocusedContainerColor = SurfaceWhite.copy(alpha = 0.3f)
        ),
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        singleLine = true
    )
}

@Composable
fun ORCareCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: androidx.compose.ui.graphics.Shape = Shapes.large,
    containerColor: Color = SurfaceWhite,
    elevation: Dp = 2.dp,
    border: BorderStroke? = null,
    accentColor: Color? = null,
    content: @Composable () -> Unit
) {
    val combinedModifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier

    Surface(
        modifier = combinedModifier,
        shape = shape,
        color = containerColor,
        shadowElevation = elevation,
        tonalElevation = 0.dp,
        border = border
    ) {
        Box {
            if (accentColor != null) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                        .background(accentColor)
                        .align(Alignment.CenterStart)
                )
            }
            content()
        }
    }
}

data class BubbleData(
    val startX: Float,
    val startY: Float,
    val size: androidx.compose.ui.unit.Dp,
    val color: Color,
    val duration: Int,
    val driftX: androidx.compose.ui.unit.Dp
)

@Composable
fun FloatingBubbleComponent(data: BubbleData) {
    val infiniteTransition = rememberInfiniteTransition(label = "bubbleTransition")
    
    val floatY by infiniteTransition.animateFloat(
        initialValue = 1.2f,
        targetValue = -0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(data.duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "floatY"
    )

    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(data.duration / 2, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(data.duration / 3, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(
                    x = (data.startX * 400).dp + (drift * data.driftX.value).dp,
                    y = (floatY * 1000).dp
                )
                .size(data.size)
                .background(
                    Brush.radialGradient(
                        colors = listOf(data.color.copy(alpha = alpha), Color.Transparent)
                    ), CircleShape
                )
        )
    }
}

@Composable
fun GradientBackground(content: @Composable () -> Unit) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(LightMint.copy(alpha = 0.4f), Color.White),
                            center = androidx.compose.ui.geometry.Offset(0f, 0f),
                            radius = 1000f
                        )
                    )
            )
            
            SimplifiedBubbleAnimation()
            
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                content()
            }
        }
    }
}

@Composable
fun SimplifiedBubbleAnimation() {
    val bubbles = remember {
        listOf(
            BubbleData(0.1f, 0.8f, 150.dp, AccentMint, 12000, 20.dp),
            BubbleData(0.8f, 0.5f, 100.dp, PrimaryOrange, 10000, (-15).dp),
            BubbleData(0.4f, 1.2f, 120.dp, LightMint, 15000, 10.dp),
            BubbleData(0.7f, 0.2f, 80.dp, SecondaryOrange, 8000, (-10).dp),
            BubbleData(0.2f, 0.4f, 60.dp, PrimaryOrange, 14000, 5.dp)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        bubbles.forEach { bubble ->
            FloatingBubbleComponent(bubble)
        }
    }
}

@Composable
fun ORCareBottomNavigation(
    navController: NavController,
    initialSelectedTab: Int = 0,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(initialSelectedTab) }
    val strings = LocalORCareStrings.current
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    LaunchedEffect(currentRoute) {
        when (currentRoute) {
            "home" -> selectedTab = 0
            "chatbot" -> selectedTab = 1
            "learning_center" -> selectedTab = 2 
            "oral_disease" -> selectedTab = 3
            "profile" -> selectedTab = 4
        }
        if (currentRoute?.startsWith("chatbot") == true) selectedTab = 1
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.9f),
        shadowElevation = 8.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(Icons.Default.Home, Icons.Filled.Home, strings.navHome, selectedTab == 0) { 
                navController.navigate("home") { popUpTo("home") { inclusive = true } }
            }
            BottomNavItem(Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Filled.Chat, strings.navChatbot, selectedTab == 1) { 
                navController.navigate("chatbot") { popUpTo("home") }
            }
            BottomNavItem(Icons.Default.School, Icons.Filled.School, strings.navEducation, selectedTab == 2) { 
                navController.navigate("learning_center") { popUpTo("home") }
            }
            BottomNavItem(Icons.Default.Coronavirus, Icons.Filled.Coronavirus, "Disease", selectedTab == 3) { 
                navController.navigate("oral_disease") { popUpTo("home") }
            }
            BottomNavItem(Icons.Default.Person, Icons.Filled.Person, strings.navProfile, selectedTab == 4) { 
                navController.navigate("profile") { popUpTo("home") }
            }
        }
    }
}


@Composable
fun BottomNavItem(
    outlineIcon: ImageVector,
    filledIcon: ImageVector,
    label: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val animatedScale by animateFloatAsState(if (isSelected) 1.2f else 1f, label = "scale")
    val animatedColor by animateColorAsState(if (isSelected) PrimaryOrange else TextSecondary, label = "color")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) { onSelect() }
            .padding(8.dp)
    ) {
        Icon(
            imageVector = if (isSelected) filledIcon else outlineIcon,
            contentDescription = label,
            tint = animatedColor,
            modifier = Modifier.size(24.dp).scale(animatedScale)
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        AnimatedVisibility(
            visible = isSelected,
            enter = expandHorizontally() + fadeIn(),
            exit = shrinkHorizontally() + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(PrimaryOrange, CircleShape)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ORCareTopAppBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = (-0.5).sp
                )
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        )
    )
}

@Composable
fun CompactSymptomCard(symptom: Symptom, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .padding(4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFF3F4F6),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = symptom.icon,
                        fontSize = 34.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            Text(
                text = symptom.title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    letterSpacing = (-0.3).sp
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TipOfTheDayCard(tip: com.simats.orcare.data.Tip) {
    ORCareGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Large Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(PrimaryOrange.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tip.icon,
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(42.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(20.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tip of the Day",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryOrange,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tip.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        lineHeight = 18.sp
                    ),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ORCareDropdown(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    imageVector: ImageVector? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                leadingIcon = if (imageVector != null) {
                    { Icon(imageVector = imageVector, contentDescription = null, tint = PrimaryOrange) }
                } else null,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = GrayBorder,
                    focusedLabelColor = PrimaryOrange,
                    unfocusedLabelColor = TextMuted
                ),
                shape = Shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(SurfaceWhite)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(text = option, color = TextPrimary) },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}


@Composable
fun SIMATSFooter(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Powered by SIMATS Engineering",
            style = MaterialTheme.typography.labelMedium.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
        )
    }
}
