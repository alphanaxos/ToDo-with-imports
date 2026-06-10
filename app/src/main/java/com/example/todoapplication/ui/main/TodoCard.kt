package com.example.todoapplication.ui.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapplication.data.Todo
import com.example.todoapplication.data.Priority
import com.example.todoapplication.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TodoCard(
    todo: Todo,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Curved rectangle all around for the card
    val cardShape = RoundedCornerShape(24.dp)

    Card(
        onClick = onEdit,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min), // Forces child layouts to match heights
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Checklist Ring Toggle (Left)
            Box(
                modifier = Modifier
                    .padding(start = 16.dp, end = 12.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(2.dp, PastelPink, CircleShape)
                    .clickable { onToggleComplete() }
                    .background(if (todo.isCompleted) PastelPink else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                if (todo.isCompleted) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 2. Task Details (Middle)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp, horizontal = 4.dp)
            ) {
                // Time label (italic pink-toned text)
                todo.dueDate?.let { dueDate ->
                    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    Text(
                        text = sdf.format(Date(dueDate)),
                        color = PastelPink,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                // Title
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Description
                if (todo.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = todo.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray,
                            textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3. Alarm bell (Right details, if set)
            if (todo.dueDate != null) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Alarm Set",
                    tint = DeepNavy,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .size(16.dp)
                )
            }

            // 4. Delete Action Button (Trash Bin icon before the canvas wave)
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Task",
                    tint = Color.Red.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }

            // 5. Priority Indicator Line (Far Right)
            val priorityColor = when (todo.priority) {
                Priority.HIGH -> PriorityHigh
                Priority.MEDIUM -> PriorityMedium
                Priority.LOW -> PriorityLow
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(8.dp)
                    .clip(
                        RoundedCornerShape(
                            topEnd = 24.dp,
                            bottomEnd = 24.dp
                        )
                    )
                    .background(priorityColor)
            )
        }
    }
}
