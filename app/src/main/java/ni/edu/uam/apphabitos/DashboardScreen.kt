package ni.edu.uam.apphabitos

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ni.edu.uam.apphabitos.ui.theme.*

data class Habit(
    val id: Int,
    val name: String,
    val goal: String,
    val category: Color,
    val isCompleted: Boolean = false
)

@Composable
fun HabitDashboard(userName: String, onToggleTheme: () -> Unit) {
    val isDark = isSystemInDarkTheme()
    val bgColor = MaterialTheme.colorScheme.background
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = if (isDark) TextSecondaryDark else TextSecondaryLight
    val cardBg = MaterialTheme.colorScheme.surface

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }

    var habits by remember {
        mutableStateOf(
            listOf(
                Habit(1, "Beber agua", "2L", CategoryHealth, true),
                Habit(2, "Leer libro", "20 min", CategoryStudy, false),
                Habit(3, "Ejercicio", "30 min", CategoryHealth, false),
                Habit(4, "Meditación", "10 min", CategoryPersonal, true),
                Habit(5, "Revisar correo", "9:00 AM", CategoryWork, true)
            )
        )
    }

    val completedCount = habits.count { it.isCompleted }
    val progress = if (habits.isNotEmpty()) completedCount.toFloat() / habits.size else 0f

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = bgColor,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryColor,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(8.dp).shadow(12.dp, RoundedCornerShape(20.dp))
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Hábito", modifier = Modifier.size(32.dp))
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(24.dp)
        ) {
            item {
                HeaderSection(
                    userName = userName,
                    textColor = textPrimary,
                    onNotificationClick = {
                        scope.launch { snackbarHostState.showSnackbar("Sin notificaciones") }
                    },
                    onThemeToggle = onToggleTheme
                )
                Spacer(modifier = Modifier.height(28.dp))
            }

            item {
                ProgressCard(progress, cardBg, textPrimary, textSecondary)
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mis Hábitos",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary
                    )
                    TextButton(onClick = { /* TODO */ }) {
                        Text("Ver todos", color = PrimaryColor, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(habits) { habit ->
                HabitItem(
                    habit = habit,
                    cardBg = cardBg,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    onToggle = {
                        habits = habits.map { 
                            if (it.id == habit.id) it.copy(isCompleted = !it.isCompleted) else it 
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                WeeklySummary(textPrimary, textSecondary)
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    if (showAddDialog) {
        AddHabitDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, goal, category ->
                val newHabit = Habit(
                    id = (habits.maxOfOrNull { it.id } ?: 0) + 1,
                    name = name,
                    goal = goal,
                    category = category,
                    isCompleted = false
                )
                habits = habits + newHabit
                showAddDialog = false
            }
        )
    }
}

@Composable
fun HeaderSection(
    userName: String,
    textColor: Color, 
    onNotificationClick: () -> Unit,
    onThemeToggle: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "¡Hola, $userName!",
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = textColor,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = "Hoy es un gran día para mejorar",
                fontSize = 15.sp,
                color = textColor.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f))
                .padding(4.dp)
        ) {
            IconButton(onClick = onThemeToggle) {
                Icon(
                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Cambiar tema",
                    tint = textColor.copy(alpha = 0.8f)
                )
            }
            IconButton(onClick = onNotificationClick) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notificaciones",
                    tint = textColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun ProgressCard(progress: Float, cardBg: Color, textPrimary: Color, textSecondary: Color) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000), label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .shadow(20.dp, RoundedCornerShape(32.dp), spotColor = PrimaryColor)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(PrimaryColor, PrimaryColor.copy(alpha = 0.8f))
                )
            )
            .padding(28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tu meta diaria",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = "¡Vas al ${(progress * 100).toInt()}%!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(20.dp))
                
                // Barra de progreso estilizada
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(20.dp))
            
            // Círculo decorativo o porcentaje extra
            Surface(
                modifier = Modifier.size(70.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "🚀",
                        fontSize = 32.sp
                    )
                }
            }
        }
    }
}

@Composable
fun HabitItem(
    habit: Habit, 
    cardBg: Color, 
    textPrimary: Color, 
    textSecondary: Color,
    onToggle: () -> Unit
) {
    val isCompleted = habit.isCompleted
    val bgItem by animateColorAsState(
        if (isCompleted) PrimaryColor.copy(alpha = 0.08f) else cardBg,
        label = "bgItem"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isCompleted) 0.dp else 4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(bgItem)
            .clickable { onToggle() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Status Checkbox Stylized
        Surface(
            modifier = Modifier
                .size(32.dp)
                .clickable { onToggle() },
            shape = RoundedCornerShape(10.dp),
            color = if (isCompleted) SuccessGreen else GrayLight.copy(alpha = 0.3f),
            border = if (!isCompleted) BorderStroke(2.dp, GrayLight) else null
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp).padding(4.dp),
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = habit.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) textPrimary.copy(alpha = 0.5f) else textPrimary,
                style = if (isCompleted) MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                ) else MaterialTheme.typography.bodyMedium
            )
            Text(
                text = habit.goal,
                fontSize = 13.sp,
                color = textSecondary,
                fontWeight = FontWeight.Medium
            )
        }

        // Category Tag
        Surface(
            color = habit.category.copy(alpha = 0.15f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .size(width = 40.dp, height = 6.dp)
                    .clip(CircleShape)
                    .background(habit.category)
            )
        }
    }
}

@Composable
fun WeeklySummary(textPrimary: Color, textSecondary: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Rendimiento Semanal",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val days = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
                val completion = listOf(true, true, false, true, true, false, false)
                days.forEachIndexed { index, day ->
                    DayIndicator(day, completion[index], textSecondary)
                }
            }
        }
    }
}

@Composable
fun DayIndicator(day: String, isCompleted: Boolean, textColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isCompleted) SuccessGreen else GrayLight.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp), tint = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = day, fontSize = 11.sp, color = textColor, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Color) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(CategoryHealth) }

    val categories = listOf(
        "Salud" to CategoryHealth,
        "Estudio" to CategoryStudy,
        "Trabajo" to CategoryWork,
        "Personal" to CategoryPersonal
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text("Nuevo Hábito", fontSize = 22.sp, fontWeight = FontWeight.Black) 
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("¿Qué hábito quieres crear?") },
                    placeholder = { Text("Ej: Meditar") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryColor)
                )
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it },
                    label = { Text("Define tu meta") },
                    placeholder = { Text("Ej: 15 min diarios") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryColor)
                )
                
                Text("Selecciona un color", fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    categories.forEach { (_, color) ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(color)
                                .clickable { selectedCategory = color }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedCategory == color) {
                                Icon(Icons.Default.Check, null, tint = Color.White)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onAdd(name, goal, selectedCategory) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Crear Hábito", fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(32.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Preview(showBackground = true, name = "Professional Light")
@Composable
fun PreviewHabitDashboardLight() {
    AppHabitosTheme(darkTheme = false) {
        HabitDashboard(userName = "Elias", onToggleTheme = {})
    }
}
