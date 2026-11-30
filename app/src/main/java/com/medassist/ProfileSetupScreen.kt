package com.medassist

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.unit.sp

@Composable
fun ProfileSetupScreen(
    initialRole: UserRole = UserRole.PATIENT,
    onProfileCompleted: (UserProfile) -> Unit,
    onCancel: () -> Unit = {}
) {
    val context = LocalContext.current
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Select...") }
    var bloodGroup by remember { mutableStateOf("Select...") }
    var medicalConditions by remember { mutableStateOf("") }
    var emergencyContact by remember { mutableStateOf("") }

    val backgroundColor = Color(0xFF0F172A)
    val primaryCyan = Color(0xFF38BDF8)
    val surfaceColor = Color(0xFF1E293B)
    val textColor = Color.White
    val hintColor = Color(0xFF94A3B8)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cancel setup and go back to login",
                        tint = hintColor
                    )
                }
            }
            Text(
                text = "Complete Your Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = primaryCyan,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Please enter your personal details to get started.",
                fontSize = 14.sp,
                color = hintColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // First & Last Name
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name", color = hintColor) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryCyan,
                        unfocusedBorderColor = surfaceColor,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        cursorColor = primaryCyan,
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name", color = hintColor) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryCyan,
                        unfocusedBorderColor = surfaceColor,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        cursorColor = primaryCyan,
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Age & Gender
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it },
                    label = { Text("Age", color = hintColor) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryCyan,
                        unfocusedBorderColor = surfaceColor,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        cursorColor = primaryCyan,
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                ProfileSetupDropdownField(
                    label = "Gender",
                    selectedValue = gender,
                    options = listOf("Male", "Female", "Other"),
                    onValueChange = { gender = it },
                    modifier = Modifier.weight(1f),
                    surfaceColor = surfaceColor,
                    primaryCyan = primaryCyan,
                    textColor = textColor,
                    hintColor = hintColor,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Blood Group Dropdown
            ProfileSetupDropdownField(
                label = "Blood Group",
                selectedValue = bloodGroup,
                options = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"),
                onValueChange = { bloodGroup = it },
                modifier = Modifier.fillMaxWidth(),
                surfaceColor = surfaceColor,
                primaryCyan = primaryCyan,
                textColor = textColor,
                hintColor = hintColor,
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = medicalConditions,
                onValueChange = { medicalConditions = it },
                label = { Text("Medical Conditions (optional)", color = hintColor) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryCyan,
                    unfocusedBorderColor = surfaceColor,
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    cursorColor = primaryCyan,
                    focusedContainerColor = surfaceColor,
                    unfocusedContainerColor = surfaceColor
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = emergencyContact,
                onValueChange = { emergencyContact = it },
                label = { Text("Emergency Contact Number", color = hintColor) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryCyan,
                    unfocusedBorderColor = surfaceColor,
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    cursorColor = primaryCyan,
                    focusedContainerColor = surfaceColor,
                    unfocusedContainerColor = surfaceColor
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, hintColor.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        if (firstName.isBlank() || lastName.isBlank()) {
                            Toast.makeText(context, "Please enter your first and last name", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (gender == "Select..." || gender.isBlank()) {
                            Toast.makeText(context, "Please select a valid Gender", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (bloodGroup == "Select..." || bloodGroup.isBlank()) {
                            Toast.makeText(context, "Please select a valid Blood Group", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val age = ageStr.toIntOrNull() ?: 25
                        val generatedCode = (100000..999999).random().toString()
                        val profile = UserProfile(
                            firstName = firstName.trim(),
                            lastName = lastName.trim(),
                            age = age,
                            gender = gender.trim(),
                            bloodGroup = bloodGroup.trim(),
                            medicalConditions = medicalConditions.trim(),
                            emergencyContact = emergencyContact.trim(),
                            role = initialRole,
                            linkingCode = generatedCode
                        )
                        onProfileCompleted(profile)
                    },
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryCyan)
                ) {
                    Text(
                        text = "Save & Continue",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileSetupDropdownField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    surfaceColor: Color,
    primaryCyan: Color,
    textColor: Color,
    hintColor: Color,
) {
    var expanded by remember { mutableStateOf(false) }
    val fullOptions = remember(options) {
        listOf("Select...") + options.filter { it != "Select..." }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selectedValue.ifBlank { "Select..." },
            onValueChange = {},
            readOnly = true,
            label = { Text(label, color = hintColor) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primaryCyan,
                unfocusedBorderColor = surfaceColor,
                focusedTextColor = textColor,
                unfocusedTextColor = if (selectedValue == "Select..." || selectedValue.isBlank()) hintColor else textColor,
                cursorColor = primaryCyan,
                focusedContainerColor = surfaceColor,
                unfocusedContainerColor = surfaceColor
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(surfaceColor)
        ) {
            fullOptions.forEach { option ->
                val isPseudo = option == "Select..."
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = if (isPseudo) hintColor else textColor,
                            fontWeight = if (isPseudo) FontWeight.Normal else FontWeight.Medium
                        )
                    },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    },
                    modifier = Modifier.background(surfaceColor)
                )
            }
        }
    }
}
