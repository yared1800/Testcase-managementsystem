package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChannelType
import com.example.data.model.DefectSeverity
import com.example.data.model.DefectStatus
import com.example.data.model.ExecutionStatus
import com.example.data.model.PlatformType
import com.example.data.model.Priority
import com.example.data.model.QaUserEntity
import com.example.data.model.UserRole
import com.example.ui.theme.ChannelConsumerApp
import com.example.ui.theme.ChannelConsumerUssd
import com.example.ui.theme.ChannelMerchantApp
import com.example.ui.theme.ChannelMerchantUssd
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.StatusBlocked
import com.example.ui.theme.StatusBlockedBg
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusFailedBg
import com.example.ui.theme.StatusPassed
import com.example.ui.theme.StatusPassedBg
import com.example.ui.theme.StatusRetest
import com.example.ui.theme.StatusRetestBg
import com.example.ui.theme.StatusUntested
import com.example.ui.theme.StatusUntestedBg

@Composable
fun ChannelBadge(channel: ChannelType, modifier: Modifier = Modifier) {
    val (bgColor, textColor, icon) = when (channel) {
        ChannelType.CONSUMER_USSD -> Triple(
            ChannelConsumerUssd.copy(alpha = 0.15f),
            ChannelConsumerUssd,
            Icons.Default.PhoneAndroid
        )
        ChannelType.CONSUMER_APP -> Triple(
            ChannelConsumerApp.copy(alpha = 0.15f),
            ChannelConsumerApp,
            Icons.Default.PhoneAndroid
        )
        ChannelType.MERCHANT_USSD -> Triple(
            ChannelMerchantUssd.copy(alpha = 0.15f),
            ChannelMerchantUssd,
            Icons.Default.Store
        )
        ChannelType.MERCHANT_APP -> Triple(
            ChannelMerchantApp.copy(alpha = 0.15f),
            ChannelMerchantApp,
            Icons.Default.Store
        )
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${channel.displayName} (${channel.shortCode})",
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun StatusBadge(status: ExecutionStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor, icon) = when (status) {
        ExecutionStatus.PASSED -> Triple(StatusPassedBg, StatusPassed, Icons.Default.CheckCircle)
        ExecutionStatus.FAILED -> Triple(StatusFailedBg, StatusFailed, Icons.Default.Warning)
        ExecutionStatus.BLOCKED -> Triple(StatusBlockedBg, StatusBlocked, Icons.Default.WarningAmber)
        ExecutionStatus.NA -> Triple(Color(0xFFF1F5F9), Color(0xFF64748B), Icons.Default.HourglassEmpty)
        ExecutionStatus.RETEST -> Triple(StatusRetestBg, StatusRetest, Icons.Default.Refresh)
        ExecutionStatus.UNTESTED -> Triple(StatusUntestedBg, StatusUntested, Icons.Default.HourglassEmpty)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = status.label,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PriorityBadge(priority: Priority, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (priority) {
        Priority.CRITICAL -> Pair(Color(0xFFFFEBEE), Color(0xFFC62828))
        Priority.HIGH -> Pair(Color(0xFFFFF3E0), Color(0xFFE65100))
        Priority.MEDIUM -> Pair(Color(0xFFE3F2FD), Color(0xFF1565C0))
        Priority.LOW -> Pair(Color(0xFFF5F5F5), Color(0xFF616161))
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
    ) {
        Text(
            text = priority.label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun SeverityBadge(severity: DefectSeverity, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (severity) {
        DefectSeverity.CRITICAL -> Pair(Color(0xFFFFCDD2), Color(0xFFB71C1C))
        DefectSeverity.MAJOR -> Pair(Color(0xFFFFE0B2), Color(0xFFE65100))
        DefectSeverity.MINOR -> Pair(Color(0xFFFFF9C4), Color(0xFFF57F17))
        DefectSeverity.TRIVIAL -> Pair(Color(0xFFE0E0E0), Color(0xFF424242))
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
    ) {
        Text(
            text = severity.label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun DefectStatusBadge(status: DefectStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (status) {
        DefectStatus.NEW -> Pair(Color(0xFFFFEBEE), Color(0xFFC62828))
        DefectStatus.IN_PROGRESS -> Pair(Color(0xFFE3F2FD), Color(0xFF1565C0))
        DefectStatus.RESOLVED -> Pair(Color(0xFFE8F5E9), Color(0xFF2E7D32))
        DefectStatus.RETEST -> Pair(Color(0xFFF3E5F5), Color(0xFF7B1FA2))
        DefectStatus.CLOSED -> Pair(Color(0xFFECEFF1), Color(0xFF455A64))
        DefectStatus.REOPENED -> Pair(Color(0xFFFFEBEE), Color(0xFFD50000))
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
    ) {
        Text(
            text = status.label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun MultiSegmentProgressBar(
    passed: Int,
    failed: Int,
    blocked: Int,
    untested: Int,
    modifier: Modifier = Modifier
) {
    val total = (passed + failed + blocked + untested).coerceAtLeast(1)
    val passWeight = passed.toFloat() / total
    val failWeight = failed.toFloat() / total
    val blockWeight = blocked.toFloat() / total
    val untestWeight = untested.toFloat() / total

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFFE0E0E0))
    ) {
        if (passWeight > 0) {
            Box(
                modifier = Modifier
                    .weight(passWeight)
                    .height(8.dp)
                    .background(StatusPassed)
            )
        }
        if (failWeight > 0) {
            Box(
                modifier = Modifier
                    .weight(failWeight)
                    .height(8.dp)
                    .background(StatusFailed)
            )
        }
        if (blockWeight > 0) {
            Box(
                modifier = Modifier
                    .weight(blockWeight)
                    .height(8.dp)
                    .background(StatusBlocked)
            )
        }
        if (untestWeight > 0) {
            Box(
                modifier = Modifier
                    .weight(untestWeight)
                    .height(8.dp)
                    .background(Color(0xFFBDBDBD))
            )
        }
    }
}

@Composable
fun AuthProfileDialog(
    users: List<QaUserEntity>,
    currentUser: QaUserEntity?,
    onSelectUser: (QaUserEntity) -> Unit,
    onRegisterUser: (name: String, email: String, role: UserRole, department: String) -> Unit,
    onDismiss: () -> Unit
) {
    var isRegistering by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("M-Pesa QA Channels") }
    var selectedRole by remember { mutableStateOf(UserRole.QA_ENGINEER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isRegistering) "Register New QA Profile" else "QA User & Role Switcher",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!isRegistering) {
                    Text(
                        text = "Current Active QA Session:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    currentUser?.let { user ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MpesaGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = user.name.take(2).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = user.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = "${user.role.label} • ${user.department}", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Switch Profile:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    users.forEach { user ->
                        val isSelected = user.id == currentUser?.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectUser(user) }
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectUser(user) }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = user.name,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${user.role.label} (${user.email})",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_name_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Corporate Email") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_email_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = department,
                        onValueChange = { department = it },
                        label = { Text("Department") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Select QA Role:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    UserRole.entries.forEach { role ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedRole = role }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(text = role.label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(text = role.level, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isRegistering) {
                Button(
                    onClick = {
                        if (name.isNotBlank() && email.isNotBlank()) {
                            onRegisterUser(name, email, selectedRole, department)
                            onDismiss()
                        }
                    },
                    modifier = Modifier.testTag("reg_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
                ) {
                    Text("Register & Log In")
                }
            } else {
                OutlinedButton(onClick = { isRegistering = true }) {
                    Text("+ Add New Profile")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (isRegistering) isRegistering = false else onDismiss()
            }) {
                Text(if (isRegistering) "Back" else "Close")
            }
        }
    )
}
