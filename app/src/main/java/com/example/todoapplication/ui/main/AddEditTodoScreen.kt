package com.example.todoapplication.ui.main

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapplication.data.DefaultDataRepository
import com.example.todoapplication.data.Priority
import com.example.todoapplication.data.Todo
import com.example.todoapplication.theme.*
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTodoScreen(
    todoId: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { DefaultDataRepository(context.applicationContext) }
    val viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(repository) }

    var todo by remember { mutableStateOf<Todo?>(null) }
    
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    
    val calendar = remember { Calendar.getInstance() }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var hasTime by remember { mutableStateOf(false) }
    var alarmTimeText by remember { mutableStateOf("02:30 PM") }
    var showTimeRollPicker by remember { mutableStateOf(false) }
    var showAlarmRollPicker by remember { mutableStateOf(false) }

    val categories = listOf("Personal", "Work", "Shopping", "Health", "Others")

    // Fetch existing Todo if editing
    LaunchedEffect(todoId) {
        if (todoId != null) {
            repository.data.first().find { it.id == todoId }?.let {
                todo = it
                title = it.title
                description = it.description
                category = it.category
                priority = it.priority
                it.dueDate?.let { dueDate ->
                    selectedDate = dueDate
                    calendar.timeInMillis = dueDate
                    hasTime = true
                    // set mock alarm time (30 mins before due date)
                    val alarmCal = Calendar.getInstance().apply { timeInMillis = dueDate }
                    alarmCal.add(Calendar.MINUTE, -30)
                    alarmTimeText = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(alarmCal.time)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGray)
    ) {
        // Draw the artistic abstract background
        AbstractBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 1. Navigation Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = DeepNavy,
                        modifier = Modifier.size(24.dp)
                    )
                }

                val headerDateFormatter = SimpleDateFormat("EEEE d MMMM", Locale.getDefault())
                Text(
                    text = headerDateFormatter.format(Date(selectedDate)),
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "•••",
                    fontSize = 18.sp,
                    color = DeepNavy,
                    modifier = Modifier.clickable { /* Options */ }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Screen title
            Text(
                text = if (todo == null) "New Task" else "Edit Task",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepNavy,
                    letterSpacing = (-0.5).sp
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Calendar Month Grid Selector
            val currentMonthCalendar = remember(selectedDate) {
                val cal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                
                val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                // Monday is column 1 in our layout
                val startPadding = (firstDayOfWeek - Calendar.MONDAY + 7) % 7
                
                val datesList = mutableListOf<Date?>()
                for (i in 0 until startPadding) {
                    datesList.add(null)
                }
                
                val calTemp = cal.clone() as Calendar
                for (i in 1..maxDays) {
                    datesList.add(calTemp.time)
                    calTemp.add(Calendar.DAY_OF_MONTH, 1)
                }
                datesList
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Header of week days
                val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    daysOfWeek.forEach { day ->
                        Text(
                            text = day,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Group calendar into weeks of 7 items
                val weeks = currentMonthCalendar.chunked(7)
                weeks.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        week.forEach { date ->
                            if (date != null) {
                                val isSelected = isSameDay(selectedDate, date.time)
                                val isSunday = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY

                                val leafShape = RoundedCornerShape(
                                    topStart = 10.dp,
                                    topEnd = 10.dp,
                                    bottomStart = 10.dp,
                                    bottomEnd = 0.dp
                                )

                                Box(
                                    modifier = Modifier
                                        .width(36.dp)
                                        .height(48.dp)
                                        .clip(leafShape)
                                        .background(
                                            when {
                                                isSelected -> LeafBgSelected
                                                isSunday -> LeafBgWeekend
                                                else -> LeafBgDefault
                                            }
                                        )
                                        .clickable {
                                            val newCal = Calendar.getInstance().apply { time = date }
                                            val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                                            newCal.set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                                            newCal.set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                                            selectedDate = newCal.timeInMillis
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val dayOfMonth = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_MONTH).toString()
                                    Text(
                                        text = dayOfMonth,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else DeepNavy
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(36.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. New Task Detail Form Card (Bottom)
            // Leaf-shape card
            val formCardShape = RoundedCornerShape(
                topStart = 32.dp,
                topEnd = 32.dp,
                bottomStart = 32.dp,
                bottomEnd = 32.dp
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = formCardShape,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    
                    // Task Title field with minimalist underline
                    Column {
                        Text(
                            text = "New Task",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        TextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = { Text("Meeting: Ux Case", color = Color.Gray.copy(alpha = 0.5f)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = PastelPink,
                                unfocusedIndicatorColor = Color.Gray.copy(alpha = 0.2f),
                                focusedTextColor = DeepNavy,
                                unfocusedTextColor = DeepNavy
                            )
                        )
                    }

                    // Notes/Description field with minimalist underline
                    Column {
                        Text(
                            text = "Notes",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        TextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text("Discuss Milton project...", color = Color.Gray.copy(alpha = 0.5f)) },
                            singleLine = false,
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp),
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = PastelPink,
                                unfocusedIndicatorColor = Color.Gray.copy(alpha = 0.2f),
                                focusedTextColor = DeepNavy,
                                unfocusedTextColor = DeepNavy
                            )
                        )
                    }

                    // Quick date selector chips row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickDateChip(
                            label = "Today",
                            backgroundColor = LeafBgWeekend,
                            textColor = DeepNavy,
                            onClick = {
                                val cal = Calendar.getInstance()
                                val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                                cal.set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                                cal.set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                                selectedDate = cal.timeInMillis
                            }
                        )

                        QuickDateChip(
                            label = "Tomorrow",
                            backgroundColor = PastelPink.copy(alpha = 0.2f),
                            textColor = Color(0xFFC25C5C),
                            onClick = {
                                val cal = Calendar.getInstance()
                                cal.add(Calendar.DAY_OF_YEAR, 1)
                                val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                                cal.set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                                cal.set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                                selectedDate = cal.timeInMillis
                            }
                        )
                    }

                    // Category scroll row (styled minimalist)
                    Column {
                        Text(
                            text = "Category",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.forEach { cat ->
                                val isSelected = category == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) DeepNavy else LeafBgDefault)
                                        .clickable { category = cat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else DeepNavy
                                    )
                                }
                            }
                        }
                    }

                    // Priority segment row
                    Column {
                        Text(
                            text = "Priority",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Priority.entries.forEach { prio ->
                                val isSelected = priority == prio
                                val prioColor = when (prio) {
                                    Priority.HIGH -> PriorityHigh
                                    Priority.MEDIUM -> PriorityMedium
                                    Priority.LOW -> PriorityLow
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) prioColor else prioColor.copy(alpha = 0.12f))
                                        .clickable { priority = prio }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = prio.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else prioColor
                                    )
                                }
                            }
                        }
                    }

                    // Time and Alarm Pickers (mock alarm text matching the mockup layout)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Time selector
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Time",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LeafBgDefault)
                                    .clickable {
                                        showTimeRollPicker = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Select Time",
                                    tint = DeepNavy,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (hasTime) sdf.format(Date(selectedDate)) else "03:00 PM",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                            }
                        }

                        // Alarm selector
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Alarm",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LeafBgDefault)
                                    .clickable {
                                        showAlarmRollPicker = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Alarm Set",
                                    tint = DeepNavy,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = alarmTimeText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // "ADD TASK" (or "SAVE TASK") Button
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                if (todo == null) {
                                    viewModel.addTodo(
                                        title = title.trim(),
                                        description = description.trim(),
                                        category = category,
                                        priority = priority,
                                        dueDate = if (hasTime) selectedDate else null
                                    )
                                } else {
                                    viewModel.updateTodo(
                                        todo = todo!!,
                                        title = title.trim(),
                                        description = description.trim(),
                                        category = category,
                                        priority = priority,
                                        dueDate = if (hasTime) selectedDate else null
                                    )
                                }
                                onBack()
                            }
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepNavy,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (todo == null) "ADD TASK" else "SAVE CHANGES",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }

                    // Time Roll Picker Dialog display
                    if (showTimeRollPicker) {
                        val cal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                        val h = cal.get(Calendar.HOUR_OF_DAY)
                        val m = cal.get(Calendar.MINUTE)
                        val initialPeriod = if (h >= 12) "PM" else "AM"
                        val initialHour = when {
                            h == 0 -> 12
                            h > 12 -> h - 12
                            else -> h
                        }
                        TimeRollPickerDialog(
                            title = "Select Time",
                            initialHour = initialHour,
                            initialMinute = m,
                            initialPeriod = initialPeriod,
                            onDismiss = { showTimeRollPicker = false },
                            onConfirm = { hour, minute, period ->
                                val h24 = when (period) {
                                    "AM" -> if (hour == 12) 0 else hour
                                    "PM" -> if (hour == 12) 12 else hour + 12
                                    else -> hour
                                }
                                cal.set(Calendar.HOUR_OF_DAY, h24)
                                cal.set(Calendar.MINUTE, minute)
                                selectedDate = cal.timeInMillis
                                hasTime = true
                                
                                // Default alarm: 30 minutes earlier
                                val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                                val alarmCal = Calendar.getInstance().apply { timeInMillis = cal.timeInMillis }
                                alarmCal.add(Calendar.MINUTE, -30)
                                alarmTimeText = sdf.format(alarmCal.time)
                                
                                showTimeRollPicker = false
                            }
                        )
                    }

                    // Alarm Roll Picker Dialog display
                    if (showAlarmRollPicker) {
                        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        val parsedDate = try { sdf.parse(alarmTimeText) } catch (e: Exception) { null }
                        val cal = Calendar.getInstance()
                        if (parsedDate != null) {
                            cal.time = parsedDate
                        } else {
                            cal.set(Calendar.HOUR_OF_DAY, 12)
                            cal.set(Calendar.MINUTE, 0)
                        }
                        val h = cal.get(Calendar.HOUR_OF_DAY)
                        val m = cal.get(Calendar.MINUTE)
                        val initialPeriod = if (h >= 12) "PM" else "AM"
                        val initialHour = when {
                            h == 0 -> 12
                            h > 12 -> h - 12
                            else -> h
                        }
                        TimeRollPickerDialog(
                            title = "Select Alarm",
                            initialHour = initialHour,
                            initialMinute = m,
                            initialPeriod = initialPeriod,
                            onDismiss = { showAlarmRollPicker = false },
                            onConfirm = { hour, minute, period ->
                                val h24 = when (period) {
                                    "AM" -> if (hour == 12) 0 else hour
                                    "PM" -> if (hour == 12) 12 else hour + 12
                                    else -> hour
                                }
                                cal.set(Calendar.HOUR_OF_DAY, h24)
                                cal.set(Calendar.MINUTE, minute)
                                alarmTimeText = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.time)
                                showAlarmRollPicker = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickDateChip(
    label: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

private fun isSameDay(time1: Long, time2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
    val cal2 = Calendar.getInstance().apply { time = Date(time2) }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
           cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    modifier: Modifier = Modifier,
    items: List<String>,
    initialIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    val rangeMultiplier = 10000
    val totalItems = items.size * rangeMultiplier
    val startIndex = (totalItems / 2) - ((totalItems / 2) % items.size) + initialIndex
    
    val itemHeight = 44.dp
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex - 1)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    
    val centerIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItemsInfo = layoutInfo.visibleItemsInfo
            if (visibleItemsInfo.isEmpty()) return@derivedStateOf startIndex
            
            val containerCenter = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 2
            var minDistance = Int.MAX_VALUE
            var closestIndex = startIndex
            for (item in visibleItemsInfo) {
                val itemCenter = item.offset + item.size / 2
                val distance = abs(containerCenter - itemCenter)
                if (distance < minDistance) {
                    minDistance = distance
                    closestIndex = item.index
                }
            }
            closestIndex
        }
    }
    
    val currentOnItemSelected by rememberUpdatedState(onItemSelected)
    LaunchedEffect(centerIndex) {
        currentOnItemSelected(centerIndex % items.size)
    }
    
    Box(
        modifier = modifier
            .height(itemHeight * 3)
            .width(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HorizontalDivider(color = PastelPink.copy(alpha = 0.5f), thickness = 1.dp)
            HorizontalDivider(color = PastelPink.copy(alpha = 0.5f), thickness = 1.dp)
        }
        
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(totalItems) { index ->
                val itemValue = items[index % items.size]
                val itemLayoutInfo = listState.layoutInfo.visibleItemsInfo.find { it.index == index }
                val scaleAndAlpha = if (itemLayoutInfo != null) {
                    val containerCenter = (listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset) / 2
                    val itemCenter = itemLayoutInfo.offset + itemLayoutInfo.size / 2
                    val distance = abs(containerCenter - itemCenter).toFloat()
                    val maxDistance = (itemHeight * 1.5f).value
                    val ratio = (1f - (distance / maxDistance).coerceIn(0f, 1f))
                    Pair(0.7f + ratio * 0.4f, 0.4f + ratio * 0.6f)
                } else {
                    Pair(0.7f, 0.4f)
                }
                
                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = itemValue,
                        fontSize = 18.sp,
                        fontWeight = if (index == centerIndex) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (index == centerIndex) DeepNavy else Color.Gray,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = scaleAndAlpha.first
                                scaleY = scaleAndAlpha.first
                                alpha = scaleAndAlpha.second
                            }
                    )
                }
            }
        }
    }
}

@Composable
fun TimeRollPickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    initialPeriod: String,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int, period: String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.width(300.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                var tempHour by remember { mutableStateOf(initialHour) }
                var tempMinute by remember { mutableStateOf(initialMinute) }
                var tempPeriod by remember { mutableStateOf(initialPeriod) }
                
                Text(
                    text = String.format(Locale.US, "%02d:%02d %s", tempHour, tempMinute, tempPeriod),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = PastelPink
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val hourItems = (1..12).map { it.toString() }
                    WheelPicker(
                        items = hourItems,
                        initialIndex = initialHour - 1,
                        onItemSelected = { index ->
                            tempHour = index + 1
                        }
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = ":", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepNavy)
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    val minuteItems = (0..59).map { String.format(Locale.US, "%02d", it) }
                    WheelPicker(
                        items = minuteItems,
                        initialIndex = initialMinute,
                        onItemSelected = { index ->
                            tempMinute = index
                        }
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    val periodItems = listOf("AM", "PM")
                    WheelPicker(
                        items = periodItems,
                        initialIndex = if (initialPeriod == "AM") 0 else 1,
                        onItemSelected = { index ->
                            tempPeriod = periodItems[index]
                        }
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = "CANCEL", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    TextButton(
                        onClick = {
                            onConfirm(tempHour, tempMinute, tempPeriod)
                        }
                    ) {
                        Text(text = "OK", color = DeepNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
