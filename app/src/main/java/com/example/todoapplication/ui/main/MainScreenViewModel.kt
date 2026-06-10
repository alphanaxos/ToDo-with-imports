package com.example.todoapplication.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapplication.data.DataRepository
import com.example.todoapplication.data.Priority
import com.example.todoapplication.data.Todo
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class MainScreenViewModel(private val dataRepository: DataRepository) : ViewModel() {
  
  private val _selectedCategory = MutableStateFlow("All")
  val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedDate = MutableStateFlow<Long?>(null)
  val selectedDate: StateFlow<Long?> = _selectedDate.asStateFlow()

  private val _statusFilter = MutableStateFlow("Active")
  val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

  private val _selectedPriority = MutableStateFlow<Priority?>(null)
  val selectedPriority: StateFlow<Priority?> = _selectedPriority.asStateFlow()

  val uiState: StateFlow<MainScreenUiState> = combine(
    dataRepository.data,
    _selectedCategory,
    _searchQuery,
    _selectedDate,
    _statusFilter,
    _selectedPriority
  ) { array ->
    @Suppress("UNCHECKED_CAST")
    val todos = array[0] as List<Todo>
    val category = array[1] as String
    val query = array[2] as String
    val selDate = array[3] as Long?
    val status = array[4] as String
    val selectedPrio = array[5] as Priority?

    val filteredTodos = todos.filter { todo ->
      val matchesCategory = category == "All" || todo.category.equals(category, ignoreCase = true)
      val matchesQuery = todo.title.contains(query, ignoreCase = true) || todo.description.contains(query, ignoreCase = true)
      
      val matchesDate = true

      val matchesStatus = when (status) {
        "Complete" -> todo.isCompleted
        "Active" -> !todo.isCompleted
        else -> true
      }

      val matchesPriority = if (selectedPrio == null) {
        true
      } else {
        todo.priority == selectedPrio
      }

      matchesCategory && matchesQuery && matchesDate && matchesStatus && matchesPriority
    }

    val totalCount = todos.size
    val completedCount = todos.count { it.isCompleted }

    MainScreenUiState.Success(
      todos = filteredTodos,
      totalCount = totalCount,
      completedCount = completedCount
    )
  }
    .catch<MainScreenUiState> { emit(MainScreenUiState.Error(it)) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MainScreenUiState.Loading
    )

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setCategoryFilter(category: String) {
    _selectedCategory.value = category
  }

  fun setSelectedDate(date: Long?) {
    _selectedDate.value = date
  }

  fun setStatusFilter(filter: String) {
    _statusFilter.value = filter
  }

  fun setSelectedPriority(priority: Priority?) {
    _selectedPriority.value = priority
  }

  private fun isSameDay(time1: Long, time2: Long): Boolean {
    val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = time1 }
    val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = time2 }
    return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
           cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
  }


  fun addTodo(title: String, description: String, category: String, priority: Priority, dueDate: Long?) {
    viewModelScope.launch {
      val newTodo = Todo(
        id = UUID.randomUUID().toString(),
        title = title,
        description = description,
        category = category,
        priority = priority,
        dueDate = dueDate
      )
      dataRepository.addTodo(newTodo)
    }
  }

  fun toggleTodoCompletion(todo: Todo) {
    viewModelScope.launch {
      val updatedTodo = todo.copy(isCompleted = !todo.isCompleted)
      dataRepository.updateTodo(updatedTodo)
    }
  }

  fun updateTodo(todo: Todo, title: String, description: String, category: String, priority: Priority, dueDate: Long?) {
    viewModelScope.launch {
      val updatedTodo = todo.copy(
        title = title,
        description = description,
        category = category,
        priority = priority,
        dueDate = dueDate
      )
      dataRepository.updateTodo(updatedTodo)
    }
  }

  fun deleteTodo(id: String) {
    viewModelScope.launch {
      dataRepository.deleteTodo(id)
    }
  }
}

sealed interface MainScreenUiState {
  object Loading : MainScreenUiState
  data class Error(val throwable: Throwable) : MainScreenUiState
  data class Success(
    val todos: List<Todo>,
    val totalCount: Int,
    val completedCount: Int
  ) : MainScreenUiState
}
