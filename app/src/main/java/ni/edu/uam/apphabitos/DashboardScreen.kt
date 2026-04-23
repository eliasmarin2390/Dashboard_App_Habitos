package ni.edu.uam.apphabitos

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun HabitDashboard() {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) BackgroundDark else BackgroundLight
    val textPrimary = if (isDark) TextPrimaryDark else TextPrimaryLight
    val textSecondary = if (isDark) TextSecondaryDark else TextSecondaryLight
    val cardBg = if (isDark) CardBackgroundDark else CardBackgroundLight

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
        containerColor = bgColor
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                HeaderSection(
                    textColor = textPrimary,
                    onNotificationClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar("No tienes nuevas notificaciones")
                        }
                    }
                )
                
                Spacer(modifier = Modifier.height(24.dp))

                // Progress Card
                ProgressCard(progress, cardBg, textPrimary, textSecondary)

                Spacer(modifier = Modifier.height(32.dp))

                // Habits Title
                Text(
                    text = "Hábitos de hoy",
                    style = MaterialTheme.typography.titleMedium,
                    color = textPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Habits List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Weekly Summary
                WeeklySummary(textPrimary, textSecondary)
                
                Spacer(modifier = Modifier.height(80.dp)) // Space for FAB
            }

            // Floating Action Button
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 16.dp),
                containerColor = PrimaryColor,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar hábito",
                    modifier = Modifier.size(30.dp)
                )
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
                scope.launch {
                    snackbarHostState.showSnackbar("Hábito \"$name\" añadido")
                }
            }
        )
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
        title = { Text("Nuevo Hábito", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del hábito") },
                    placeholder = { Text("Ej: Leer") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it },
                    label = { Text("Meta") },
                    placeholder = { Text("Ej: 20 min o 2L") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                
                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { (label, color) ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { selectedCategory = color }
                                .padding(4.dp)
                        ) {
                            if (selectedCategory == color) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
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
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Añadir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = PrimaryColor)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun HeaderSection(textColor: Color, onNotificationClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hola, Ana 👋",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = "¡Qué alegría verte de nuevo!",
                fontSize = 14.sp,
                color = textColor.copy(alpha = 0.7f)
            )
        }
        IconButton(onClick = onNotificationClick) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notificaciones",
                modifier = Modifier.size(28.dp),
                tint = textColor
            )
        }
    }
}

@Composable
fun ProgressCard(progress: Float, cardBg: Color, textPrimary: Color, textSecondary: Color) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000), label = ""
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Progreso de hoy",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Vas por muy buen camino",
                    fontSize = 14.sp,
                    color = textSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                // Barra de progreso personalizada
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(GrayLight)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(PrimaryColor)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(24.dp))
            
            Text(
                text = "${(progress * 100).toInt()}%",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = PrimaryColor
            )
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .clickable { onToggle() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Status indicator
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (habit.isCompleted) SuccessGreen else GrayLight.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            if (habit.isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = habit.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = textPrimary,
                style = if (habit.isCompleted) MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                ) else MaterialTheme.typography.bodyMedium
            )
            Text(
                text = habit.goal,
                fontSize = 12.sp,
                color = textSecondary
            )
        }

        // Category dot
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(habit.category)
        )
    }
}

@Composable
fun WeeklySummary(textPrimary: Color, textSecondary: Color) {
    val days = listOf("L", "M", "X", "J", "V", "S", "D")
    val completion = listOf(true, true, false, true, false, false, false)

    Column {
        Text(
            text = "Resumen semanal",
            style = MaterialTheme.typography.titleMedium,
            color = textPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEachIndexed { index, day ->
                DayCircle(day, completion[index], textSecondary)
            }
        }
    }
}

@Composable
fun DayCircle(day: String, isCompleted: Boolean, textColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isCompleted) SuccessGreen else GrayLight.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = day, fontSize = 12.sp, color = textColor)
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun PreviewHabitDashboardLight() {
    AppHabitosTheme(darkTheme = false) {
        HabitDashboard()
    }
}

@Preview(showBackground = true, name = "Dark Mode")
@Composable
fun PreviewHabitDashboardDark() {
    AppHabitosTheme(darkTheme = true) {
        HabitDashboard()
    }
}
