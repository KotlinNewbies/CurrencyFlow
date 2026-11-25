package com.fluida.currencyflow.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
                        Toast.makeText(context, "Feature coming soon", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            item {
                SettingItem(
                    title = UiText.StringResource(R.string.account_reset_password).asString(),
                    currentValue = "",
                    onClick = {
                        Toast.makeText(context, "Feature coming soon", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            item {
                SettingItem(
                    title = UiText.StringResource(R.string.account_change_avatar).asString(),
                    currentValue = "",
                    onClick = {
                        Toast.makeText(context, "Feature coming soon", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            item {
                SettingItem(
                    title = UiText.StringResource(R.string.account_delete_account).asString(),
                    currentValue = "",
                    onClick = {
                        Toast.makeText(context, "Feature coming soon", Toast.LENGTH_SHORT).show()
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
}
