package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.animateColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.CalculatorAction
import com.example.ui.CalculatorViewModel
import com.example.ui.CalculatorViewModelFactory
import com.example.ui.theme.*
import kotlinx.coroutines.launch

enum class AppState {
    LOADING, SETUP_PIN, ENTER_PIN, CALCULATOR, HISTORY, VAULT_SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as CalculatorApplication
        val viewModel: CalculatorViewModel by viewModels { CalculatorViewModelFactory(app.repository) }
        val appLockManager = app.appLockManager

        setContent {
            val colorSchemeName by appLockManager.colorScheme.collectAsStateWithLifecycle(initialValue = "Default")
            val appColors = when (colorSchemeName) {
                "Ocean Blue" -> OceanColors
                "Sunset Gold" -> SunsetColors
                else -> BentoColors
            }

            MyApplicationTheme(appColors = appColors) {
                CalculatorApp(viewModel, appLockManager)
            }
        }
    }
}

@Composable
fun CalculatorApp(viewModel: CalculatorViewModel, appLockManager: com.example.data.AppLockManager) {
    val coroutineScope = rememberCoroutineScope()
    
    val hasPin by appLockManager.hasPin.collectAsStateWithLifecycle(initialValue = null)
    val isRgbEnabled by appLockManager.isRgbEffectEnabled.collectAsStateWithLifecycle(initialValue = false)
    
    var currentState by remember { mutableStateOf(AppState.LOADING) }

    LaunchedEffect(hasPin) {
        if (hasPin == null) {
            currentState = AppState.LOADING
        } else if (currentState == AppState.LOADING) {
            currentState = AppState.CALCULATOR
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.systemBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (currentState) {
                AppState.LOADING -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                AppState.SETUP_PIN -> {
                    PinScreen(
                        title = "Set Vault PIN",
                        onPinComplete = { pin ->
                            coroutineScope.launch { 
                                appLockManager.setPin(pin) 
                                currentState = AppState.VAULT_SETTINGS
                            }
                        }
                    )
                }
                AppState.ENTER_PIN -> {
                    PinScreen(
                        title = "Enter Vault PIN",
                        onPinComplete = { pin ->
                            coroutineScope.launch { 
                                val valid = appLockManager.checkPin(pin)
                                if (valid) {
                                    currentState = AppState.VAULT_SETTINGS
                                }
                            }
                        }
                    )
                }
                AppState.CALCULATOR -> {
                    CalculatorScreen(
                        viewModel = viewModel,
                        isRgbEnabled = isRgbEnabled,
                        onOpenHistory = { currentState = AppState.HISTORY },
                        onOpenVault = {
                            if (hasPin == false) {
                                currentState = AppState.SETUP_PIN
                            } else {
                                currentState = AppState.ENTER_PIN
                            }
                        }
                    )
                }
                AppState.HISTORY -> {
                    HistoryScreen(
                        viewModel = viewModel,
                        onBack = { currentState = AppState.CALCULATOR }
                    )
                }
                AppState.VAULT_SETTINGS -> {
                    VaultSettingsScreen(
                        appLockManager = appLockManager,
                        onBack = { currentState = AppState.CALCULATOR },
                        onChangePin = { currentState = AppState.SETUP_PIN }
                    )
                }
            }
        }
    }
}

@Composable
fun PinScreen(title: String, onPinComplete: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    val maxPinLength = 4
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(LocalAppColors.current.buttonSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Lock, contentDescription = "Lock", modifier = Modifier.size(40.dp), tint = LocalAppColors.current.textButtonSecondary)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light), color = LocalAppColors.current.textPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Enter your 4-digit code to access", color = LocalAppColors.current.textSecondary, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(48.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            for (i in 0 until maxPinLength) {
                val isFilled = i < pin.length
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isFilled) LocalAppColors.current.textButtonSecondary else LocalAppColors.current.display)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(64.dp))
        
        PinKeypad(
            onNumber = { num ->
                if (pin.length < maxPinLength) {
                    pin += num
                    if (pin.length == maxPinLength) {
                        onPinComplete(pin)
                        pin = ""
                    }
                }
            },
            onDelete = {
                if (pin.isNotEmpty()) pin = pin.dropLast(1)
            }
        )
    }
}

@Composable
fun PinKeypad(onNumber: (String) -> Unit, onDelete: () -> Unit) {
    val view = androidx.compose.ui.platform.LocalView.current
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "DEL")
    )
    
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        for (row in keys) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                for (key in row) {
                    if (key.isEmpty()) {
                        Spacer(modifier = Modifier.size(80.dp, 64.dp))
                    } else if (key == "DEL") {
                        IconButton(
                            onClick = {
                                view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                                onDelete()
                            },
                            modifier = Modifier.size(80.dp, 64.dp).background(LocalAppColors.current.buttonDefault, RoundedCornerShape(16.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Backspace, contentDescription = "Delete", modifier = Modifier.size(28.dp), tint = LocalAppColors.current.textButtonSecondary)
                        }
                    } else {
                        Button(
                            onClick = {
                                view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                                onNumber(key)
                            },
                            modifier = Modifier.size(80.dp, 64.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.buttonDefault)
                        ) {
                            Text(key, fontSize = 28.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    isRgbEnabled: Boolean,
    onOpenHistory: () -> Unit,
    onOpenVault: () -> Unit
) {
    val expression by viewModel.expression.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LocalAppColors.current.buttonSecondary)
                        .clickable(onClick = onOpenVault),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = "Vault", tint = LocalAppColors.current.textButtonSecondary, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text("VAULT CALC", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = LocalAppColors.current.textHeader, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF4CAF50)))
                        Text("Encrypted Session", fontSize = 10.sp, color = LocalAppColors.current.textSecondary)
                    }
                }
            }
            IconButton(onClick = onOpenHistory) {
                Icon(imageVector = Icons.Default.History, contentDescription = "History", tint = LocalAppColors.current.textHeader)
            }
        }
        
        // Display Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(LocalAppColors.current.display)
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression,
                fontSize = 24.sp,
                textAlign = TextAlign.End,
                color = LocalAppColors.current.textSecondary,
                lineHeight = 32.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = result,
                fontSize = 56.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.End,
                color = LocalAppColors.current.textPrimary,
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        CalculatorKeypad(viewModel, isRgbEnabled, onOpenVault)
    }
}

@Composable
fun CalculatorKeypad(viewModel: CalculatorViewModel, isRgbEnabled: Boolean, onOpenVault: () -> Unit) {
    val buttons = listOf(
        listOf("sin", "cos", "tan", "log"),
        listOf("C", "(", ")", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "DEL", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (row in buttons) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (btn in row) {
                    val color = when (btn) {
                        "C", "(", ")", "%", "DEL" -> LocalAppColors.current.buttonDefault
                        "=", "+", "-", "*", "/" -> if (btn == "=") LocalAppColors.current.buttonAccent else LocalAppColors.current.buttonSecondary
                        "sin", "cos", "tan", "log" -> LocalAppColors.current.buttonSci
                        else -> LocalAppColors.current.buttonDefault
                    }
                    val textColor = when (btn) {
                        "C", "(", ")", "%", "DEL" -> LocalAppColors.current.textButtonSecondary
                        "=", "+", "-", "*", "/" -> if (btn == "=") LocalAppColors.current.textButtonAccent else LocalAppColors.current.textButtonSecondary
                        "sin", "cos", "tan", "log" -> LocalAppColors.current.textHeader
                        else -> Color.White
                    }
                    CalculatorButton(
                        text = btn,
                        color = color,
                        textColor = textColor,
                        isRgbEnabled = isRgbEnabled,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (btn) {
                                "C" -> viewModel.onAction(CalculatorAction.Clear)
                                "DEL" -> viewModel.onAction(CalculatorAction.Delete)
                                "=" -> {
                                    if (viewModel.expression.value == "0000") {
                                        viewModel.onAction(CalculatorAction.Clear)
                                        onOpenVault()
                                    } else {
                                        viewModel.onAction(CalculatorAction.Calculate)
                                    }
                                }
                                "+", "-", "*", "/" -> viewModel.onAction(CalculatorAction.Operator(btn))
                                "sin", "cos", "tan", "log" -> viewModel.onAction(CalculatorAction.Function(btn))
                                else -> viewModel.onAction(CalculatorAction.Number(btn))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(text: String, color: Color, textColor: Color, isRgbEnabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val view = androidx.compose.ui.platform.LocalView.current
    
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "rgb_transition")
    val rgbColor by infiniteTransition.animateColor(
        initialValue = Color.Red,
        targetValue = Color.Red,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.keyframes {
                durationMillis = 3000
                Color.Red at 0
                Color.Yellow at 500
                Color.Green at 1000
                Color.Cyan at 1500
                Color.Blue at 2000
                Color.Magenta at 2500
                Color.Red at 3000
            },
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "rgb_color"
    )

    Box(
        modifier = modifier
            .aspectRatio(1.2f)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isRgbEnabled) rgbColor.copy(alpha = 0.3f) else color)
            .then(
                if (isRgbEnabled) Modifier.border(2.dp, rgbColor, RoundedCornerShape(16.dp))
                else Modifier
            )
            .clickable(onClick = {
                view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                onClick()
            }),
        contentAlignment = Alignment.Center
    ) {
        if (text == "DEL") {
            Icon(imageVector = Icons.Default.Backspace, contentDescription = "Delete", tint = textColor)
        } else {
            Text(text = text, fontSize = if (text.length > 2) 14.sp else 24.sp, color = textColor, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun HistoryScreen(viewModel: CalculatorViewModel, onBack: () -> Unit) {
    val history by viewModel.history.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = LocalAppColors.current.textPrimary)
            }
            Text("Calculation History", style = MaterialTheme.typography.titleLarge, color = LocalAppColors.current.textPrimary, modifier = Modifier.weight(1f))
            IconButton(onClick = { viewModel.onAction(CalculatorAction.ClearHistory) }) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear History", tint = DarkError)
            }
        }
        
        if (history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No history yet.", color = LocalAppColors.current.textSecondary, fontSize = 18.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(history) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LocalAppColors.current.display)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = item.expression, color = LocalAppColors.current.textSecondary, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "= ${item.result}", color = LocalAppColors.current.textButtonSecondary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VaultSettingsScreen(
    appLockManager: com.example.data.AppLockManager,
    onBack: () -> Unit,
    onChangePin: () -> Unit
) {
    val context = LocalContext.current
    val lockedApps by appLockManager.lockedApps.collectAsStateWithLifecycle(initialValue = emptySet())
    val isRgbEnabled by appLockManager.isRgbEffectEnabled.collectAsStateWithLifecycle(initialValue = false)
    val colorSchemeName by appLockManager.colorScheme.collectAsStateWithLifecycle(initialValue = "Default")
    val coroutineScope = rememberCoroutineScope()

    var installedApps by remember { mutableStateOf<List<android.content.pm.ApplicationInfo>>(emptyList()) }

    LaunchedEffect(Unit) {
        val pm = context.packageManager
        installedApps = pm.getInstalledApplications(android.content.pm.PackageManager.GET_META_DATA)
            .filter { (it.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0 }
            .sortedBy { pm.getApplicationLabel(it).toString() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = LocalAppColors.current.textPrimary)
            }
            Text("Vault Settings", style = MaterialTheme.typography.titleLarge, color = LocalAppColors.current.textPrimary, modifier = Modifier.weight(1f))
        }

        Button(
            onClick = onChangePin,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.buttonSecondary)
        ) {
            Text("Change App Lock PIN", color = LocalAppColors.current.textPrimary)
        }

        Button(
            onClick = {
                val intent = android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
                context.startActivity(intent)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LocalAppColors.current.buttonSecondary)
        ) {
            Text("Enable App Locker Permission", color = LocalAppColors.current.textPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        var expanded by remember { mutableStateOf(false) }
        val themes = listOf("Default", "Ocean Blue", "Sunset Gold")

        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(LocalAppColors.current.display)
                    .clickable { expanded = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Calculator Theme", color = LocalAppColors.current.textPrimary)
                    Text(colorSchemeName, color = LocalAppColors.current.textSecondary, fontSize = 12.sp)
                }
            }
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(LocalAppColors.current.display)
            ) {
                themes.forEach { themeName ->
                    DropdownMenuItem(
                        text = { Text(themeName, color = LocalAppColors.current.textPrimary) },
                        onClick = {
                            coroutineScope.launch { appLockManager.setColorScheme(themeName) }
                            expanded = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LocalAppColors.current.display)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("RGB Keyboard Effect", color = LocalAppColors.current.textPrimary, modifier = Modifier.weight(1f))
            Switch(
                checked = isRgbEnabled,
                onCheckedChange = { checked ->
                    coroutineScope.launch {
                        appLockManager.toggleRgbEffect(checked)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Select Apps to Lock", color = LocalAppColors.current.textHeader, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(installedApps) { appInfo ->
                val packageName = appInfo.packageName
                val label = context.packageManager.getApplicationLabel(appInfo).toString()
                val isLocked = lockedApps.contains(packageName)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LocalAppColors.current.display)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, color = LocalAppColors.current.textPrimary, modifier = Modifier.weight(1f))
                    Switch(
                        checked = isLocked,
                        onCheckedChange = { checked ->
                            coroutineScope.launch {
                                appLockManager.toggleAppLock(packageName, checked)
                            }
                        }
                    )
                }
            }
        }
    }
}
