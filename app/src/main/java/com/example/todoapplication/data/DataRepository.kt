package com.example.todoapplication.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

interface DataRepository {
  val data: Flow<List<Todo>>
  suspend fun addTodo(todo: Todo)
  suspend fun updateTodo(todo: Todo)
  suspend fun deleteTodo(id: String)
}

class DefaultDataRepository(context: Context) : DataRepository {
  private val dbHelper = TodoDatabaseHelper(context.applicationContext)
  private val _data = MutableStateFlow<List<Todo>>(emptyList())
  override val data: Flow<List<Todo>> = _data.asStateFlow()

  init {
    refresh()
  }

  private fun refresh() {
    _data.value = dbHelper.getAllTodos()
  }

  override suspend fun addTodo(todo: Todo) = withContext(Dispatchers.IO) {
    dbHelper.insertTodo(todo)
    refresh()
  }

  override suspend fun updateTodo(todo: Todo) = withContext(Dispatchers.IO) {
    dbHelper.updateTodo(todo)
    refresh()
  }

  override suspend fun deleteTodo(id: String) = withContext(Dispatchers.IO) {
    dbHelper.deleteTodo(id)
    refresh()
  }
}
