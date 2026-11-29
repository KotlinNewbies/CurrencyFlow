package com.fluida.currencyflow.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.fluida.currencyflow.R
import com.fluida.currencyflow.ui.components.LogoutConfirmDialog
import com.fluida.currencyflow.ui.navigation.Nawigacja
import com.fluida.currencyflow.util.UiText
import com.fluida.currencyflow.viewmodel.SettingsViewModel

private val czcionkaQuicksandAccount = FontFamily(
    Font(R.font.quicksand_variable, FontWeight.Normal)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showEmailDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = UiText.StringResource(R.string.account_settings_title).asString(),
                        fontFamily = czcionkaQuicksandAccount,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 28.sp,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.navigateUp()
                        }
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.rounded_arrow_back_24),
                            contentDescription = UiText.StringResource(R.string.action_back).asString(),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SettingItem(
                    title = UiText.StringResource(R.string.account_change_email).asString(),
                    currentValue = "",
                    onClick = {
                        showEmailDialog = true
                    }
                )
            }

            item {
                SettingItem(
                    title = UiText.StringResource(R.string.account_reset_password).asString(),
                    currentValue = "",
                    onClick = {
                        showPasswordDialog = true
                    }
                )
            }

            item {
                SettingItem(
                    title = UiText.StringResource(R.string.account_change_avatar).asString(),
                    currentValue = "",
                    onClick = {
                        Toast.makeText(context, "Zmiana awatara wkrótce", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            item {
                SettingItem(
                    title = UiText.StringResource(R.string.account_delete_account).asString(),
                    currentValue = "",
                    onClick = {
                        showDeleteDialog = true
                    },
                    titleColor = MaterialTheme.colorScheme.error
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                SettingItem(
                    title = UiText.StringResource(R.string.logout_btn).asString(),
                    currentValue = "",
                    onClick = {
                        showLogoutDialog = true
                    },
                    titleColor = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                viewModel.logout()
                showLogoutDialog = false
                navController.popBackStack(Nawigacja.Dom.route, inclusive = false)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    // Dialog zmiany e-maila
    if (showEmailDialog) {
        var newEmail by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showEmailDialog = false },
            title = { Text(UiText.StringResource(R.string.account_change_email).asString()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newEmail,
                        onValueChange = { newEmail = it },
                        label = { Text("Nowy e-mail") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Aktualne hasło") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newEmail.isNotBlank() && password.isNotBlank()) {
                            viewModel.changeEmail(newEmail, password) { success, message ->
                                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                if (success) {
                                    showEmailDialog = false
                                }
                            }
                        } else {
                            Toast.makeText(context, "Wypełnij wszystkie pola", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Zapisz")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmailDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }

    // Dialog zmiany hasła
    if (showPasswordDialog) {
        var oldPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text(UiText.StringResource(R.string.account_reset_password).asString()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = oldPassword,
                        onValueChange = { oldPassword = it },
                        label = { Text("Stare hasło") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("Nowe hasło (min. 6 znaków)") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Potwierdź nowe hasło") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            oldPassword.isBlank() || newPassword.isBlank() -> {
                                Toast.makeText(context, "Wypełnij wszystkie pola", Toast.LENGTH_SHORT).show()
                            }
                            newPassword.length < 6 -> {
                                Toast.makeText(context, "Nowe hasło musi mieć min. 6 znaków", Toast.LENGTH_SHORT).show()
                            }
                            newPassword != confirmPassword -> {
                                Toast.makeText(context, "Nowe hasła nie zgadzają się", Toast.LENGTH_SHORT).show()
                            }
                            else -> {
                                viewModel.changePassword(oldPassword, newPassword) { success, message ->
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                    if (success) {
                                        showPasswordDialog = false
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text("Zmień")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }

    // Dialog usunięcia konta
    if (showDeleteDialog) {
        var password by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(UiText.StringResource(R.string.account_delete_account).asString(), color = MaterialTheme.colorScheme.error) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Czy na pewno chcesz usunąć konto? Tej operacji nie można cofnąć. Wpisz swoje hasło, aby potwierdzić:")
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Hasło") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (password.isNotBlank()) {
                            viewModel.deleteAccount(password) { success, message ->
                                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                if (success) {
                                    showDeleteDialog = false
                                    navController.popBackStack(Nawigacja.Dom.route, inclusive = false)
                                }
                            }
                        } else {
                            Toast.makeText(context, "Wpisz hasło", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Usuń konto")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }
}
