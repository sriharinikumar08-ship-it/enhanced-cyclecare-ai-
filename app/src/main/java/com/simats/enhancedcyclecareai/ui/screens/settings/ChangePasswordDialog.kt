package com.simats.enhancedcyclecareai.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.data.api.ApiClient
import com.simats.enhancedcyclecareai.data.model.ChangePasswordRequest
import com.simats.enhancedcyclecareai.data.repository.AuthRepository
import com.simats.enhancedcyclecareai.data.session.SessionManager
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TaglineMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import kotlinx.coroutines.launch

private val GreenUpdateButton = Color(0xFF10B981) // Vibrant, modern emerald green
private val ErrorRedBg = Color(0xFFFEE2E2)
private val ErrorRedText = Color(0xFFDC2626)

/**
 * Update / Change Password dialog displayed from Hamburger menu / Settings.
 * For authenticated users to update their password.
 * Requires: Current Password, New Password, and Confirm New Password.
 * Authenticates against existing MySQL password hash.
 */
@Composable
fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onPasswordUpdatedSuccessfully: () -> Unit = onDismiss
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val session = remember { SessionManager.getInstance(context) }
    val userEmail = session.getUserEmail() ?: ""

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var isCurrentPasswordVisible by remember { mutableStateOf(false) }
    var isNewPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {
                // Title
                Text(
                    text = "Update Password",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleDark
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Enter your current password and choose a new secure password.",
                    fontSize = 12.sp,
                    color = SubtitleMuted,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Error message banner
                if (!errorMessage.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ErrorRedBg, RoundedCornerShape(8.dp))
                            .border(1.dp, ErrorRedText.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ErrorRedText
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // 1. Current Password Field
                Text(
                    text = "Current Password",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = {
                        currentPassword = it
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter current password", fontSize = 13.sp, color = TaglineMuted) },
                    singleLine = true,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(10.dp),
                    visualTransformation = if (isCurrentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = { isCurrentPasswordVisible = !isCurrentPasswordVisible },
                            enabled = !isLoading
                        ) {
                            Icon(
                                painter = painterResource(id = if (isCurrentPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_off),
                                contentDescription = "Toggle visibility",
                                tint = SubtitleMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder,
                        focusedTextColor = TitleDark,
                        unfocusedTextColor = TitleDark
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2. New Password Field
                Text(
                    text = "New Password",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Minimum 8 characters", fontSize = 13.sp, color = TaglineMuted) },
                    singleLine = true,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(10.dp),
                    visualTransformation = if (isNewPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = { isNewPasswordVisible = !isNewPasswordVisible },
                            enabled = !isLoading
                        ) {
                            Icon(
                                painter = painterResource(id = if (isNewPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_off),
                                contentDescription = "Toggle visibility",
                                tint = SubtitleMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder,
                        focusedTextColor = TitleDark,
                        unfocusedTextColor = TitleDark
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Confirm New Password Field
                Text(
                    text = "Confirm New Password",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Re-enter new password", fontSize = 13.sp, color = TaglineMuted) },
                    singleLine = true,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(10.dp),
                    visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible },
                            enabled = !isLoading
                        ) {
                            Icon(
                                painter = painterResource(id = if (isConfirmPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_off),
                                contentDescription = "Toggle visibility",
                                tint = SubtitleMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = FieldBorder,
                        focusedTextColor = TitleDark,
                        unfocusedTextColor = TitleDark
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Buttons: Cancel & Green Update Password
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isLoading,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TitleDark)
                    ) {
                        Text("Cancel", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            when {
                                currentPassword.isBlank() -> {
                                    errorMessage = "Please enter your current password"
                                }
                                newPassword.isBlank() -> {
                                    errorMessage = "Please enter a new password"
                                }
                                newPassword.length < 8 -> {
                                    errorMessage = "New password must be at least 8 characters long"
                                }
                                newPassword != confirmPassword -> {
                                    errorMessage = "New passwords do not match"
                                }
                                newPassword == currentPassword -> {
                                    errorMessage = "New password cannot be the same as current password"
                                }
                                userEmail.isBlank() -> {
                                    errorMessage = "User session expired. Please log in again."
                                }
                                else -> {
                                    errorMessage = null
                                    isLoading = true
                                    scope.launch {
                                        val repo = AuthRepository()
                                        val result = repo.changePassword(
                                            ChangePasswordRequest(
                                                email = userEmail,
                                                currentPassword = currentPassword,
                                                newPassword = newPassword,
                                                confirmPassword = confirmPassword
                                            )
                                        )
                                        isLoading = false
                                        result.onSuccess { response ->
                                            Toast.makeText(
                                                context,
                                                if (response.message.isNotBlank()) response.message else "Password Updated Successfully",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onPasswordUpdatedSuccessfully()
                                        }.onFailure { err ->
                                            errorMessage = err.message ?: "Failed to update password. Please try again."
                                        }
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GreenUpdateButton,
                            contentColor = Color.White
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Updating...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Update Password", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
