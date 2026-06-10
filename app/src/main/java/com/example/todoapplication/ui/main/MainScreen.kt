package com.example.todoapplication.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AssignmentLate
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.todoapplication.AddEditTodo
import com.example.todoapplication.data.DefaultDataRepository
import com.example.todoapplication.data.Priority
import com.example.todoapplication.data.Todo
import com.example.todoapplication.theme.CategoryPersonal
import com.example.todoapplication.theme.DeepNavy
import com.example.todoapplication.theme.LeafBgDefault
import com.example.todoapplication.theme.LeafBgSelected
import com.example.todoapplication.theme.LeafBgWeekend
import com.example.todoapplication.theme.PastelPink
import com.example.todoapplication.theme.PriorityHigh
import com.example.todoapplication.theme.PriorityLow
import com.example.todoapplication.theme.PriorityMedium
import com.example.todoapplication.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainScreen(
  onItemClick: (NavKey) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current.applicationContext
  val viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(DefaultDataRepository(context)) }
  
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
  val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
  val selectedPriority by viewModel.selectedPriority.collectAsStateWithLifecycle()

  Scaffold(
      modifier = modifier,
      floatingActionButton = {
          FloatingActionButton(
              onClick = {
                  onItemClick(AddEditTodo(null))
              },
              containerColor = Color.White,
              contentColor = DeepNavy,
              shape = CircleShape,
              elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
              modifier = Modifier
                  .size(56.dp)
                  .padding(bottom = 8.dp)
          ) {
              Icon(
                  imageVector = Icons.Default.Add, 
                  contentDescription = "Add Task",
                  modifier = Modifier.size(28.dp)
              )
          }
      },
      floatingActionButtonPosition = FabPosition.Center,
      containerColor = Color.Transparent
  ) { paddingValues ->
      Box(
          modifier = Modifier
              .fillMaxSize()
              .padding(paddingValues)
      ) {
          // Draw artistic abstract painted background
          AbstractBackground()

          when (state) {
              MainScreenUiState.Loading -> {
                  Box(
                      modifier = Modifier.fillMaxSize(),
                      contentAlignment = Alignment.Center
                  ) {
                      CircularProgressIndicator(color = PastelPink)
                  }
              }
              is MainScreenUiState.Error -> {
                  Box(
                      modifier = Modifier.fillMaxSize(),
                      contentAlignment = Alignment.Center
                  ) {
                      Text("Error: ${(state as MainScreenUiState.Error).throwable.message}")
                  }
              }
              is MainScreenUiState.Success -> {
                  val successState = state as MainScreenUiState.Success
                  
                  MainContent(
                      todos = successState.todos,
                      selectedCategory = selectedCategory,
                      searchQuery = searchQuery,
                      selectedDate = selectedDate,
                      statusFilter = statusFilter,
                      selectedPriority = selectedPriority,
                      onCategorySelect = { viewModel.setCategoryFilter(it) },
                      onSearchQueryChange = { viewModel.setSearchQuery(it) },
                      onDateSelect = { viewModel.setSelectedDate(it) },
                      onStatusSelect = { viewModel.setStatusFilter(it) },
                      onPrioritySelect = { viewModel.setSelectedPriority(it) },
                      onToggleComplete = { viewModel.toggleTodoCompletion(it) },
                      onEdit = { todo ->
                          onItemClick(AddEditTodo(todo.id))
                      },
                      onDelete = { viewModel.deleteTodo(it.id) }
                  )
              }
          }
      }
  }
}

@Composable
fun MainContent(
    todos: List<Todo>,
    selectedCategory: String,
    searchQuery: String,
    selectedDate: Long?,
    statusFilter: String,
    selectedPriority: Priority?,
    onCategorySelect: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDateSelect: (Long?) -> Unit,
    onStatusSelect: (String) -> Unit,
    onPrioritySelect: (Priority?) -> Unit,
    onToggleComplete: (Todo) -> Unit,
    onEdit: (Todo) -> Unit,
    onDelete: (Todo) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // 1. Header (Camel case day & date or "All Dates", bold ToDo List title, menu ellipsis)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                // Formatted as day, then date or "All Dates"
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val daySdf = SimpleDateFormat("EEEE", Locale.getDefault())
                    val dateSdf = SimpleDateFormat("d MMMM", Locale.getDefault())
                    val subtitleText = "${daySdf.format(Date())} ${dateSdf.format(Date())}"
                    
                    Text(
                        text = subtitleText,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "ToDo List",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepNavy,
                        letterSpacing = (-0.5).sp
                    )
                )
            }
            
            // Ellipsis Menu Icon
            Text(
                text = "•••",
                fontSize = 20.sp,
                color = DeepNavy,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clickable { /* More options */ }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Horizontal Leaf Date Selector (Static day-tracker showing today's date highlighted)
        val calendarDates = remember {
            val list = mutableListOf<Date>()
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -3) // 3 days ago
            for (i in 0..6) {
                list.add(cal.time)
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            list
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            calendarDates.forEach { date ->
                val isToday = isSameDay(System.currentTimeMillis(), date.time)
                DateItem(
                    date = date,
                    isSelected = isToday
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Status link tabs: "All", "Complete", "Active" (Default is Active showing pending tasks)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statuses = listOf("All", "Complete", "Active")
            statuses.forEachIndexed { index, status ->
                val isSelected = statusFilter == status
                Text(
                    text = status,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp,
                    color = if (isSelected) DeepNavy else Color.Gray.copy(alpha = 0.8f),
                    modifier = Modifier
                        .clickable { onStatusSelect(status) }
                        .padding(horizontal = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Search bar (Clean and compact)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search tasks...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PastelPink,
                unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Category filter chips row
        val categories = listOf("All", "Work", "Personal", "Shopping", "Health", "Others")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) DeepNavy else Color.White)
                        .border(
                            1.dp,
                            if (isSelected) DeepNavy else Color.Gray.copy(alpha = 0.2f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onCategorySelect(cat) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 6. Priority filter chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // "All" Priorities Chip
            val isAllSelected = selectedPriority == null
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isAllSelected) DeepNavy else Color.White)
                    .border(
                        1.dp,
                        if (isAllSelected) DeepNavy else Color.Gray.copy(alpha = 0.2f),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { onPrioritySelect(null) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "All Priorities",
                    fontSize = 12.sp,
                    fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isAllSelected) Color.White else Color.Gray
                )
            }

            Priority.entries.forEach { prio ->
                val isSelected = selectedPriority == prio
                val prioColor = when (prio) {
                    Priority.HIGH -> PriorityHigh
                    Priority.MEDIUM -> PriorityMedium
                    Priority.LOW -> PriorityLow
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) prioColor else Color.White)
                        .border(
                            1.dp,
                            if (isSelected) prioColor else Color.Gray.copy(alpha = 0.2f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onPrioritySelect(prio) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${prio.name.lowercase().replaceFirstChar { it.titlecase() }} Priority",
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else prioColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 7. Tasks List (displays all active/pending tasks matching criteria by default)
        if (todos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AssignmentLate,
                        contentDescription = "No tasks",
                        tint = DeepNavy.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Yay! All Caught Up",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 72.dp) // extra padding for bottom FAB
            ) {
                items(todos, key = { it.id }) { todo ->
                    TodoCard(
                        todo = todo,
                        onToggleComplete = { onToggleComplete(todo) },
                        onEdit = { onEdit(todo) },
                        onDelete = { onDelete(todo) }
                    )
                }
            }
        }
    }
}

@Composable
fun DateItem(
    date: Date,
    isSelected: Boolean
) {
    val daySdf = SimpleDateFormat("d", Locale.getDefault())
    val weekSdf = SimpleDateFormat("EEE", Locale.getDefault())
    val isSunday = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY

    val shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = 16.dp,
        bottomEnd = 0.dp
    )

    Column(
        modifier = Modifier
            .width(44.dp)
            .height(72.dp)
            .clip(shape)
            .background(
                when {
                    isSelected -> LeafBgSelected
                    isSunday -> LeafBgWeekend
                    else -> LeafBgDefault
                }
            )
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = daySdf.format(date),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (isSelected) Color.White else DeepNavy
        )
        Text(
            text = weekSdf.format(date),
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White.copy(alpha = 0.9f) else TextMuted
        )
    }
}

private fun isSameDay(time1: Long, time2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
    val cal2 = Calendar.getInstance().apply { time = Date(time2) }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
           cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}
