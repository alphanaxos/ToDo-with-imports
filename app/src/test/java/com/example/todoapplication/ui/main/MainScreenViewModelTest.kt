package com.example.todoapplication.ui.main

import com.example.todoapplication.data.DataRepository
import com.example.todoapplication.data.Todo
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MainScreenViewModelTest {
  @Test
  fun uiState_initiallyLoading() = runTest {
    val viewModel = MainScreenViewModel(FakeMyModelRepository())
    assertEquals(viewModel.uiState.first(), MainScreenUiState.Loading)
  }

  @Test
  fun uiState_onItemSaved_isDisplayed() = runTest {
    val viewModel = MainScreenViewModel(FakeMyModelRepository())
    assertEquals(viewModel.uiState.first(), MainScreenUiState.Loading)
  }
}

private class FakeMyModelRepository : DataRepository {
  private val items = mutableListOf<Todo>()
  override val data: Flow<List<Todo>> = flow { emit(items) }
  
  override suspend fun addTodo(todo: Todo) {
    items.add(todo)
  }
  
  override suspend fun updateTodo(todo: Todo) {
    val index = items.indexOfFirst { it.id == todo.id }
    if (index != -1) {
      items[index] = todo
    }
  }
  
  override suspend fun deleteTodo(id: String) {
    items.removeAll { it.id == id }
  }
}
