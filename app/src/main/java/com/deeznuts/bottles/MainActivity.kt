package com.deeznuts.bottles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deeznuts.bottles.ui.theme.BottlesTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BottlesTheme {
                BottlesApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun BottlesApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            when (currentDestination) {
                AppDestinations.HOME -> Calendar(modifier = Modifier.padding(innerPadding))
                AppDestinations.BOTTLE -> BottleScreen(modifier = Modifier.padding(innerPadding))
                else -> Greeting(name = "Android", modifier = Modifier.padding(innerPadding))
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home),
    BOTTLE("Bottle", Icons.Default.Delete),
    FAVORITES("Favorites", Icons.Default.Favorite),
    PROFILE("Profile", Icons.Default.AccountBox),
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Composable
fun Calendar(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val calendarDataSource = remember { CalendarDataSource(context) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var eventCounts by remember { mutableStateOf<Map<LocalDate, Int>>(emptyMap()) }

    val currentMonth = remember { YearMonth.now() }
    val daysInMonth = (1..currentMonth.lengthOfMonth()).map { currentMonth.atDay(it) }
    val firstDayOfMonth = currentMonth.atDay(1).dayOfWeek
    val startingOffset = (firstDayOfMonth.value - DayOfWeek.MONDAY.value + 7) % 7
    val calendarDays = List<LocalDate?>(startingOffset) { null } + daysInMonth

    LaunchedEffect(currentMonth) {
        calendarDataSource.addDummyEvents()
        eventCounts = daysInMonth.associateWith { date ->
            calendarDataSource.getEventCountForDay(date)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Month and Year header
        Text(
            text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${currentMonth.year}",
            modifier = Modifier.padding(16.dp),
            textAlign = TextAlign.Center
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val daySize = maxWidth / 7
            Column {
                // Days of the week header
                Row {
                    DayOfWeek.entries.forEach { dayOfWeek ->
                        Text(
                            text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                            modifier = Modifier.size(daySize),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Calendar grid
                calendarDays.chunked(7).forEach { week ->
                    Row {
                        week.forEach { day ->
                            val isSelected = day == selectedDate
                            Day(
                                date = day,
                                modifier = Modifier.size(daySize),
                                isSelected = isSelected,
                                onClick = { if (day != null) selectedDate = day },
                                eventCount = day?.let { eventCounts[it] } ?: 0
                            )
                        }
                        // Fill remaining space for the last row
                        if (week.size < 7) {
                            repeat(7 - week.size) {
                                Box(modifier = Modifier.size(daySize))
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = {
                calendarDataSource.addEventForDate(selectedDate)
                val newCount = calendarDataSource.getEventCountForDay(selectedDate)
                eventCounts = eventCounts + (selectedDate to newCount)
            }) {
                Text("+")
            }
            Button(onClick = {
                calendarDataSource.removeLastEventForDate(selectedDate)
                val newCount = calendarDataSource.getEventCountForDay(selectedDate)
                eventCounts = eventCounts + (selectedDate to newCount)
            }) {
                Text("-")
            }
        }
    }
}

@Composable
fun Day(
    date: LocalDate?,
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    eventCount: Int,
    onClick: () -> Unit
) {
    val backgroundColor = when (eventCount) {
        0 -> Color.White
        1 -> Color.Green
        in 2..4 -> Color.Yellow
        in 5..10 -> Color(0xFFFFA500) // Orange
        else -> Color.Red
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(if (date != null) backgroundColor else Color.Transparent)
            .then(if (isSelected) Modifier.border(BorderStroke(2.dp, Color.Black), CircleShape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        date?.let {
            val textColor = when (backgroundColor) {
                Color.White, Color.Yellow, Color(0xFFFFA500) -> Color.Black
                else -> Color.White
            }
            Text(
                text = it.dayOfMonth.toString(),
                color = textColor
            )
        }
    }
}


@Composable
fun BottleScreen(modifier: Modifier = Modifier) {
    var timerValue by rememberSaveable { mutableStateOf(300) }
    var isTimerRunning by rememberSaveable { mutableStateOf(false) }
    var dimScreen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning, timerValue) {
        if (isTimerRunning) {
            if (timerValue > 0) {
                delay(1000)
                timerValue--
            } else {
                dimScreen = true
                isTimerRunning = false
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (dimScreen) Color.Black.copy(alpha = 0.5f) else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(300.dp)
                .clip(CircleShape)
                .background(Color.DarkGray)
                .clickable {
                    if (dimScreen) {
                        dimScreen = false
                        timerValue = 300
                        isTimerRunning = true
                    } else {
                        isTimerRunning = !isTimerRunning
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${timerValue / 60}:${(timerValue % 60).toString().padStart(2, '0')}",
                style = androidx.compose.ui.text.TextStyle(fontSize = 50.sp)
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BottlesTheme {
        Greeting("Android")
    }
}
