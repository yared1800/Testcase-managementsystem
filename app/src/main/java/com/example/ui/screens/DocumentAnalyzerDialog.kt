package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlatformType
import com.example.ui.theme.MpesaGreen

@Composable
fun DocumentAnalyzerDialog(
    initialDocTitle: String? = null,
    initialDocContent: String? = null,
    initialPlatform: PlatformType = PlatformType.CONSUMER,
    onDismiss: () -> Unit,
    onGenerate: (docTitle: String, contentText: String, targetPlatform: PlatformType) -> Unit
) {
    val context = LocalContext.current

    var selectedFileName by remember {
        mutableStateOf(initialDocTitle ?: "M-Pesa_Consumer_Merchant_Journey_BRD_v3.pdf")
    }
    var selectedFileType by remember {
        mutableStateOf(
            when {
                selectedFileName.endsWith(".pdf", ignoreCase = true) -> "PDF Document"
                selectedFileName.endsWith(".docx", ignoreCase = true) || selectedFileName.endsWith(".doc", ignoreCase = true) -> "Word Document (DOCX)"
                selectedFileName.endsWith(".pptx", ignoreCase = true) || selectedFileName.endsWith(".ppt", ignoreCase = true) -> "PowerPoint (PPT)"
                selectedFileName.endsWith(".png", ignoreCase = true) || selectedFileName.endsWith(".jpg", ignoreCase = true) -> "Journey Wireframe / Diagram Image"
                else -> "Business Requirement Document"
            }
        )
    }
    var documentContent by remember {
        mutableStateOf(
            initialDocContent ?: (
                "BUSINESS REQUIREMENT & USER JOURNEY SPECIFICATION:\n" +
                "1. Consumer dials *334# to pay merchant via Buy Goods or Paybill. System prompts for Till Number.\n" +
                "2. Hakikisha name confirmation pops up on USSD session. If subscriber pauses for > 20s, session cleanly times out.\n" +
                "3. Consumer mobile app alternative: User scans store dynamic QR code, balance is verified, biometric touch signs transaction.\n" +
                "4. Merchant Platform: Store cashier receives instant push alert on M-Pesa for Business App, and owner can dial *234# to check Till float."
            )
        )
    }
    var selectedPlatform by remember { mutableStateOf(initialPlatform) }

    // Android Document Picker for Word (.docx), PDF (.pdf), PPT (.pptx), text (.txt)
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            var fileName = "Imported_Requirement_Document.pdf"
            context.contentResolver.query(it, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex)
                }
            }
            selectedFileName = fileName
            selectedFileType = when {
                fileName.endsWith(".pdf", ignoreCase = true) -> "PDF Document"
                fileName.endsWith(".docx", ignoreCase = true) || fileName.endsWith(".doc", ignoreCase = true) -> "Word Document (DOCX)"
                fileName.endsWith(".pptx", ignoreCase = true) || fileName.endsWith(".ppt", ignoreCase = true) -> "PowerPoint Presentation (PPT)"
                else -> "Business Requirement Spec"
            }
            // Read stream preview
            try {
                context.contentResolver.openInputStream(it)?.bufferedReader()?.use { reader ->
                    val text = reader.readText().take(600)
                    if (text.isNotBlank()) {
                        documentContent = "SPECIFICATION EXTRACT FROM $fileName:\n$text"
                    }
                }
            } catch (_: Exception) {
                documentContent = "Imported $fileName for M-Pesa requirements analysis."
            }
        }
    }

    // Android Photo Picker for User Journey diagrams, wireframe flows, and architecture screenshots
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            selectedFileName = "User_Journey_Flowchart_${System.currentTimeMillis() % 1000}.png"
            selectedFileType = "Journey Diagram / Wireframe Image"
            documentContent = "USER JOURNEY DIAGRAM SPECIFICATION:\n" +
                    "Visual Flow: Subscriber launches Lipa na M-Pesa -> Inputs Till -> Hakikisha confirmation -> PIN authorization.\n" +
                    "Merchant Side: Instant SMS notification, Business App notification, and Till float increment."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MpesaGreen.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MpesaGreen, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("AI Test Case Preparation", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("Generate accurate test cases from Word, PDF, PPT, or Images", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                // Quick Sample Presets (User friendly 1-tap tester)
                item {
                    Text(
                        text = "⚡ Quick Preset (Tap to Load Sample BRD):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MpesaGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MpesaGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.clickable {
                                selectedFileName = "M-Pesa_LipaNaMpesa_Journey_BRD.pdf"
                                selectedFileType = "PDF Document"
                                selectedPlatform = PlatformType.CONSUMER
                                documentContent = "BUSINESS REQUIREMENT & USER JOURNEY SPECIFICATION:\n" +
                                        "1. Consumer dials *334# to pay merchant via Buy Goods or Paybill. System prompts for Till Number.\n" +
                                        "2. Hakikisha name confirmation pops up on USSD session. If subscriber pauses for > 20s, session cleanly times out.\n" +
                                        "3. Consumer mobile app alternative: User scans store dynamic QR code, balance is verified, biometric touch signs transaction.\n" +
                                        "4. Merchant Platform: Store cashier receives instant push alert on M-Pesa for Business App, and owner can dial *234# to check Till float."
                            }
                        ) {
                            Text(
                                text = "Lipa na M-Pesa (BRD)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MpesaGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Surface(
                            color = Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
                            modifier = Modifier.clickable {
                                selectedFileName = "Airtime_Bundle_Purchase_Specs.docx"
                                selectedFileType = "Word Document (DOCX)"
                                selectedPlatform = PlatformType.CONSUMER
                                documentContent = "REQUIREMENT SPEC: AIRTIME & INTERNET BUNDLE PURCHASE:\n" +
                                        "1. Main Account Purchase: User selects Tunukiwa 5GB data @ KES 500 for Self using M-Pesa Main Account balance.\n" +
                                        "2. Reward Account Purchase (Bonga Points): User redeems 2,000 Bonga Points from Reward Account to Gift a 2GB bundle to another phone number.\n" +
                                        "3. Consumer App Flow: Quick checkout with biometric verification, SMS confirmation within 3s."
                            }
                        ) {
                            Text(
                                text = "Airtime & Bundles (Word)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Surface(
                            color = Color(0xFFF3E8FF),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF9333EA).copy(alpha = 0.4f)),
                            modifier = Modifier.clickable {
                                selectedFileName = "Merchant_Float_Settlement_Diagram.pptx"
                                selectedFileType = "PowerPoint Presentation (PPT)"
                                selectedPlatform = PlatformType.MERCHANT
                                documentContent = "MERCHANT PLATFORM USER JOURNEY SPECIFICATION:\n" +
                                        "1. Till Float Inquiry: Store owner dials *234# to view Till balance with 4-digit Store PIN.\n" +
                                        "2. Reversals: Store owner initiates transaction rollback for mistaken payment via *234# within 120 minutes.\n" +
                                        "3. Business App Statements: Manager exports 30-day PDF ledger without app memory crash."
                            }
                        ) {
                            Text(
                                text = "Merchant Float (PPT)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7E22CE),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "1. Browse or Attach Local File:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                documentPickerLauncher.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                        "application/msword",
                                        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                        "application/vnd.ms-powerpoint",
                                        "text/plain",
                                        "*/*"
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Browse PDF/Word/PPT", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Browse Image/Diagram", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Selected File Card with Format Pill
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MpesaGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = selectedFileName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(text = selectedFileType, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                color = MpesaGreen.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "Ready",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MpesaGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "2. Target Platform Scope:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedPlatform == PlatformType.CONSUMER,
                            onClick = { selectedPlatform = PlatformType.CONSUMER },
                            label = { Text("Consumer (USSD *334# & App)", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedPlatform == PlatformType.MERCHANT,
                            onClick = { selectedPlatform = PlatformType.MERCHANT },
                            label = { Text("Merchant (USSD *234# & Biz App)", fontSize = 11.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "3. Business Requirement & Journey Text Spec:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = documentContent,
                        onValueChange = { documentContent = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("doc_content_input"),
                        placeholder = { Text("Paste BRD text, user story, or journey steps...") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onGenerate(selectedFileName, documentContent, selectedPlatform)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("generate_test_cases_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate Test Cases", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
