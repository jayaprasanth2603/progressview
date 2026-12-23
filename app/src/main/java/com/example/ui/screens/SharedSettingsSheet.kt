package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserRole
import com.example.data.prefs.UserSettings
import com.example.ui.components.GlassCard3D
import com.example.ui.components.IconOrb3D
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.PerformanceMode
import com.example.ui.theme.PvTheme
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsPanelContent(
    settings: UserSettings,
    currentRole: UserRole,
    onThemeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentPreset) -> Unit,
    onPerfChange: (PerformanceMode) -> Unit,
    onSplashToggle: (Boolean) -> Unit,
    onReducedMotionToggle: (Boolean) -> Unit,
    onSwitchRoleDemo: (UserRole) -> Unit,
    onResetDemoData: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pv = PvTheme.colors
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(title = "Appearance & 3D Engine", subtitle = "Customize theme, accent colors & GPU performance")

        GlassCard3D(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.Palette, pv.primaryGlow, size = 38.dp, iconSize = 19.dp)
                    Text("Color Theme", style = MaterialTheme.typography.titleMedium)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val active = settings.themeMode == mode
                        Surface(
                            onClick = { onThemeChange(mode) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else pv.cardInner,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.primary else pv.glassBorder,
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Text("Accent Preset", style = MaterialTheme.typography.titleSmall, color = pv.textMuted)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentPreset.entries.forEach { preset ->
                        val active = settings.accentPreset == preset
                        val swatch = if (pv.isDark) preset.primaryDark else preset.primaryLight
                        Surface(
                            onClick = { onAccentChange(preset) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) swatch.copy(alpha = 0.22f) else pv.cardInner,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) swatch else pv.glassBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = preset.label.substringBefore(" /"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        GlassCard3D(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.Speed, pv.accentPurple, size = 38.dp, iconSize = 19.dp)
                    Text("Performance Mode", style = MaterialTheme.typography.titleMedium)
                }
                PerformanceMode.entries.forEach { mode ->
                    val active = settings.performanceMode == mode
                    Surface(
                        onClick = { onPerfChange(mode) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) pv.accentPurple.copy(alpha = 0.18f) else pv.cardInner,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) pv.accentPurple else pv.glassBorder.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (active) pv.accentPurple else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mode.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = pv.textMuted
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("3D Splash Animation", style = MaterialTheme.typography.titleSmall)
                        Text("Disable on low-end devices for faster launch", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    }
                    Switch(checked = settings.splashEnabled, onCheckedChange = onSplashToggle)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reduced Motion", style = MaterialTheme.typography.titleSmall)
                        Text("Minimize floating particles & animated tilts", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    }
                    Switch(checked = settings.reducedMotion, onCheckedChange = onReducedMotionToggle)
                }
            }
        }

        // Demo Mode Quick Switcher
        GlassCard3D(modifier = Modifier.fillMaxWidth(), accentBorder = pv.accentCyan.copy(alpha = 0.45f), contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.SwapHoriz, pv.accentCyan, size = 38.dp, iconSize = 19.dp)
                    Column {
                        Text("Demo Mode Portal Switcher", style = MaterialTheme.typography.titleMedium)
                        Text("Instant presentation switching (Sample/Demo Data)", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserRole.entries.forEach { role ->
                        val active = currentRole == role
                        Surface(
                            onClick = { if (!active) onSwitchRoleDemo(role) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) pv.accentCyan.copy(alpha = 0.22f) else pv.cardInner,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    1.dp,
                                    if (active) pv.accentCyan else pv.glassBorder,
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (active) "● ${role.label}" else role.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = if (active) pv.accentCyan else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Security & Reset Info
        GlassCard3D(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconOrb3D(Icons.Rounded.Security, pv.success, size = 38.dp, iconSize = 19.dp)
                    Column {
                        Text("Database & Security", style = MaterialTheme.typography.titleMedium)
                        Text("Room SQLite (MySQL-schema compatible) • SHA-256 Auth", style = MaterialTheme.typography.bodySmall, color = pv.textMuted)
                    }
                }
                OutlinedButton(
                    onClick = { confirmReset = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Sample Demo Data")
                }
                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = pv.danger, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout", color = pv.danger, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Restore Demo Database?") },
            text = { Text("This resets all students, marks, attendance, placements, and audit logs back to the initial sample dataset.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetDemoData()
                }) { Text("Reset Now", color = pv.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}
