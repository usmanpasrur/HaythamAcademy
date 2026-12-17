package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.PlayerAvatar
import com.example.ui.theme.MatiksBg
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksCoral
import com.example.ui.theme.MatiksEmerald
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextMuted
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary

@Composable
fun OnboardingScreen(
    suggestedName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onCompleteSetup: (username: String, displayName: String, avatarIndex: Int) -> Unit
) {
    val defaultHandle = remember(suggestedName) {
        suggestedName.lowercase()
            .replace(Regex("[^a-z0-9_]"), "")
            .take(18)
            .ifBlank { "player_${(100..999).random()}" }
    }

    var username by remember { mutableStateOf(defaultHandle) }
    var selectedAvatar by remember { mutableIntStateOf(0) }
    var acceptedTerms by remember { mutableStateOf(false) }
    var acceptedPrivacy by remember { mutableStateOf(false) }

    val cleanUsername = username.trim().replace("@", "")
    val isUsernameValid = Regex("^[a-zA-Z0-9_]{3,24}$").matches(cleanUsername)
    val canContinue = isUsernameValid && acceptedTerms && acceptedPrivacy && !isSubmitting

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MatiksBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(modifier = Modifier.widthIn(max = 460.dp)) {
                Text(
                    text = "CHOOSE A USERNAME",
                    style = MaterialTheme.typography.displayMedium,
                    color = MatiksTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "You can make changes later in your profile.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MatiksTextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Avatar picker row
                Text(
                    text = "PICK YOUR ARENA AVATAR",
                    style = MaterialTheme.typography.labelLarge,
                    color = MatiksTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (idx in 0..5) {
                        val isSelected = selectedAvatar == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clickable { selectedAvatar = idx }
                                .testTag("avatar_option_$idx"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MatiksLime.copy(alpha = 0.16f) else MatiksSurfaceElevated,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MatiksLime else MatiksBorder
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PlayerAvatar(
                                    avatarIndex = idx,
                                    initials = cleanUsername.take(2).uppercase().ifBlank { "MK" },
                                    size = 38.dp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { input ->
                        username = input.filter { it.isLetterOrDigit() || it == '_' }.take(24)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    singleLine = true,
                    prefix = {
                        Text(
                            text = "@ ",
                            color = MatiksLime,
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    trailingIcon = {
                        if (isUsernameValid) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Valid username",
                                tint = MatiksLime
                            )
                        }
                    },
                    label = { Text("Username") },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MatiksLime,
                        unfocusedBorderColor = MatiksBorder,
                        focusedTextColor = MatiksTextPrimary,
                        unfocusedTextColor = MatiksTextPrimary,
                        focusedContainerColor = MatiksSurface,
                        unfocusedContainerColor = MatiksSurface,
                        focusedLabelColor = MatiksLime,
                        unfocusedLabelColor = MatiksTextSecondary
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isUsernameValid) "Username is available" else "Use 3–24 letters, numbers, or underscores",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUsernameValid) MatiksEmerald else MatiksTextMuted
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Before you continue card (matches screenshot 3)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MatiksSurface,
                    border = BorderStroke(1.dp, MatiksBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Before you continue",
                            style = MaterialTheme.typography.titleMedium,
                            color = MatiksTextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val target = !(acceptedTerms && acceptedPrivacy)
                                    acceptedTerms = target
                                    acceptedPrivacy = target
                                }
                                .padding(vertical = 4.dp)
                                .testTag("accept_all_checkbox"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = acceptedTerms && acceptedPrivacy,
                                onCheckedChange = { checked ->
                                    acceptedTerms = checked
                                    acceptedPrivacy = checked
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MatiksLime,
                                    checkmarkColor = MatiksOnLime,
                                    uncheckedColor = MatiksTextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Accept All",
                                style = MaterialTheme.typography.titleMedium,
                                color = MatiksLime
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { acceptedTerms = !acceptedTerms }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = acceptedTerms,
                                onCheckedChange = { acceptedTerms = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MatiksLime,
                                    checkmarkColor = MatiksOnLime,
                                    uncheckedColor = MatiksTextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "I accept the Terms of Service",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MatiksTextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { acceptedPrivacy = !acceptedPrivacy }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = acceptedPrivacy,
                                onCheckedChange = { acceptedPrivacy = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MatiksLime,
                                    checkmarkColor = MatiksOnLime,
                                    uncheckedColor = MatiksTextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "I accept the Privacy Policy",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MatiksTextPrimary
                            )
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MatiksCoral
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        onCompleteSetup(
                            cleanUsername,
                            suggestedName.ifBlank { cleanUsername },
                            selectedAvatar
                        )
                    },
                    enabled = canContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_continue_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MatiksLime,
                        contentColor = MatiksOnLime,
                        disabledContainerColor = MatiksSurfaceElevated,
                        disabledContentColor = MatiksTextMuted
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MatiksOnLime,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "CONTINUE TO ARENA",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
