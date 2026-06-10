package com.example.todoapplication.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class TodoDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "todos.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "todos"
        
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_PRIORITY = "priority"
        private const val COLUMN_DUE_DATE = "due_date"
        private const val COLUMN_IS_COMPLETED = "is_completed"
        private const val COLUMN_CREATED_AT = "created_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID TEXT PRIMARY KEY,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_CATEGORY TEXT,
                $COLUMN_PRIORITY TEXT,
                $COLUMN_DUE_DATE INTEGER,
                $COLUMN_IS_COMPLETED INTEGER DEFAULT 0,
                $COLUMN_CREATED_AT INTEGER
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun getAllTodos(): List<Todo> {
        val todoList = mutableListOf<Todo>()
        val db = readableDatabase
        val cursor = db.query(TABLE_NAME, null, null, null, null, null, "$COLUMN_CREATED_AT DESC")
        
        if (cursor.moveToFirst()) {
            do {
                todoList.add(cursor.toTodo())
            } while (cursor.moveToNext())
        }
        cursor.close()
        return todoList
    }

    fun insertTodo(todo: Todo): Long {
        val db = writableDatabase
        return db.insert(TABLE_NAME, null, todo.toContentValues())
    }

    fun updateTodo(todo: Todo): Int {
        val db = writableDatabase
        return db.update(TABLE_NAME, todo.toContentValues(), "$COLUMN_ID = ?", arrayOf(todo.id))
    }

    fun deleteTodo(id: String): Int {
        val db = writableDatabase
        return db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id))
    }

    private fun Cursor.toTodo(): Todo {
        val id = getString(getColumnIndexOrThrow(COLUMN_ID))
        val title = getString(getColumnIndexOrThrow(COLUMN_TITLE))
        val description = getString(getColumnIndexOrThrow(COLUMN_DESCRIPTION))
        val category = getString(getColumnIndexOrThrow(COLUMN_CATEGORY))
        val priorityStr = getString(getColumnIndexOrThrow(COLUMN_PRIORITY))
        val priority = try { Priority.valueOf(priorityStr) } catch(e: Exception) { Priority.MEDIUM }
        val dueDateIndex = getColumnIndexOrThrow(COLUMN_DUE_DATE)
        val dueDate = if (isNull(dueDateIndex)) null else getLong(dueDateIndex)
        val isCompleted = getInt(getColumnIndexOrThrow(COLUMN_IS_COMPLETED)) == 1
        val createdAt = getLong(getColumnIndexOrThrow(COLUMN_CREATED_AT))

        return Todo(
            id = id,
            title = title,
            description = description,
            category = category,
            priority = priority,
            dueDate = dueDate,
            isCompleted = isCompleted,
            createdAt = createdAt
        )
    }

    private fun Todo.toContentValues(): ContentValues {
        return ContentValues().apply {
            put(COLUMN_ID, id)
            put(COLUMN_TITLE, title)
            put(COLUMN_DESCRIPTION, description)
            put(COLUMN_CATEGORY, category)
            put(COLUMN_PRIORITY, priority.name)
            put(COLUMN_DUE_DATE, dueDate)
            put(COLUMN_IS_COMPLETED, if (isCompleted) 1 else 0)
            put(COLUMN_CREATED_AT, createdAt)
        }
    }
}
