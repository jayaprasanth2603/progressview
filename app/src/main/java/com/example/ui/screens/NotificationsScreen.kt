package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.NotificationEntity
import com.example.data.local.NotificationPriority
import com.example.data.local.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowButton
import com.example.ui.components.IconOrb3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PvTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    role: UserRole,
    canBroadcast: Boolean,
    onMarkRead: (Int) -> Unit,
    onMarkAllRead: () -> Unit,
    onPostNotification: (title: String, message: String, targetRole: String, priority: String, category: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    val visible = remember(notifications, role) {
        if (role == UserRole.ADMIN) notifications
        else notifications.filter { it.targetRole == "ALL" || it.targetRole == role.name }
    }
    var filterPriority by remember { mutableStateOf("ALL") }
    var showComposer by remember { mutableStateOf(false) }

    val filtered = remember(visible, filterPriority) {
        if (filterPriority == "ALL") visible else visible.filter { it.priority == filterPriority }
    }
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Notification Center",
                subtitle = "${visible.count { !it.isRead }} unread alerts",
                actionLabel = "Mark All Read",
                onAction = onMarkAllRead
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "URGENT", "IMPORTANT", "NORMAL").forEach { p ->
                    FilterChip(
                        selected = filterPriority == p,
                        onClick = { filterPriority = p },
                        label = { Text(p.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
        }
        if (canBroadcast) {
            item {
                GlowButton(
                    text = "Broadcast Announcement",
                    icon = Icons.Rounded.AddAlert,
                    onClick = { showComposer = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No notifications",
                    message = "You're all caught up! New updates will appear here.",
                    icon = Icons.Rounded.DoneAll
                )
            }
        } else {
            items(filtered, key = { it.id }) { n ->
                val color = when (n.priority) {
                    NotificationPriority.URGENT.name -> pv.danger
                    NotificationPriority.IMPORTANT.name -> pv.warning
                    else -> pv.primaryGlow
                }
                GlassCard3D(
                    modifier = Modifier.fillMaxWidth(),
                    accentBorder = if (!n.isRead) color else null,
                    onClick = { if (!n.isRead) onMarkRead(n.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        IconOrb3D(
                            icon = if (n.priority == NotificationPriority.URGENT.name) Icons.Rounded.PriorityHigh else Icons.Rounded.Notifications,
                            color = color,
                            size = 42.dp,
                            iconSize = 20.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = n.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (!n.isRead) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(text = n.priority, color = color)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = n.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${n.category} • ${n.targetRole}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = pv.textMuted
                                )
                                Text(
                                    text = dateFmt.format(Date(n.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = pv.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComposer) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("ALL") }
        var priority by remember { mutableStateOf("IMPORTANT") }
        var category by remember { mutableStateOf("Announcement") }

        AlertDialog(
            onDismissRequest = { showComposer = false },
            title = { Text("New Broadcast Notification") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message") }, minLines = 3, shape = RoundedCornerShape(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ALL", "STUDENT", "TEACHER").forEach { r ->
                            FilterChip(selected = target == r, onClick = { target = r }, label = { Text(r) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("NORMAL", "IMPORTANT", "URGENT").forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onPostNotification(title, body, target, priority, category)
                    showComposer = false
                }) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { showComposer = false }) { Text("Cancel") }
            }
        )
    }
}
