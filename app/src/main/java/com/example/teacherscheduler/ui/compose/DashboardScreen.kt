package com.example.teacherscheduler.ui.compose

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.teacherscheduler.model.Class
import com.example.teacherscheduler.model.Meeting
import com.example.teacherscheduler.ui.compose.components.*
import com.example.teacherscheduler.ui.theme.*
import com.example.teacherscheduler.viewmodel.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel(),
    onNavigateToAddClass: () -> Unit,
    onNavigateToAddMeeting: () -> Unit
) {
    val uiState by viewModel.dashboardState.collectAsStateWithLifecycle()
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPrimary)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                MinimalTopArea(
                    greeting = uiState.greeting,
                    subtitle = getCurrentDate()
                )
            }

            item {
                NextClassHeroCard(
                    nextClass = uiState.todayClasses.firstOrNull(),
                    totalClassesToday = uiState.todayClassesCount
                )
            }

            item {
                Text(
                    text = "Ongoing",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary
                )
            }

            if (uiState.todayClasses.isNotEmpty()) {
                itemsIndexed(uiState.todayClasses.chunked(2)) { _, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { classItem ->
                            ClassGridCard(
                                classItem = classItem,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                item {
                    EmptyState(
                        icon = Icons.Outlined.School,
                        title = "No Classes Today",
                        subtitle = "Enjoy your free day!"
                    )
                }
            }

            // ==================== MEETINGS ====================

            item {
                Text(
                    text = "Meetings",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary
                )
            }

            if (uiState.upcomingMeetings.isNotEmpty()) {
                items(uiState.upcomingMeetings) { meeting ->
                    PremiumCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = meeting.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = meeting.getFormattedTime(),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                item {
                    EmptyState(
                        icon = Icons.Outlined.Event,
                        title = "No Meetings Today",
                        subtitle = "Add a meeting to see it here"
                    )
                }
            }
        }

        // FAB
        IconCircleButton(
            icon = Icons.Default.Add,
            onClick = onNavigateToAddClass,
            contentDescription = "Add",
            size = 56.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        }
    }
}

@Composable
private fun MinimalTopArea(greeting: String, subtitle: String) {
    Column {
        Text(greeting, style = MaterialTheme.typography.headlineMedium)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun getCurrentDate(): String {
    val format = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    return format.format(Date())
}

@Composable
private fun NextClassHeroCard(nextClass: Class?, totalClassesToday: Int) {
    PremiumCard {
        Column {
            Text("NEXT CLASS")
            Text(nextClass?.title ?: "No classes")
        }
    }
}

@Composable
private fun ClassGridCard(classItem: Class, modifier: Modifier = Modifier) {
    PremiumCard(modifier = modifier) {
        Column {
            Text(classItem.title)
            Text(classItem.getFormattedTime())
        }
    }
}