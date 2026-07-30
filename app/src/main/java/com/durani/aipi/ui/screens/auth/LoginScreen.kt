package com.durani.aipi.ui.screens.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.durani.aipi.ui.components.GlassCard
import com.durani.aipi.ui.components.NeonButton
import com.durani.aipi.ui.theme.NeonBlue
import com.durani.aipi.ui.theme.NeonPurple
import com.facebook.CallbackManager

@Composable
fun LoginScreen(
    callbackManager: CallbackManager,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var showManualForm by remember { mutableStateOf(false) }
    var pageNameInput by remember { mutableStateOf("") }
    var pageIdInput by remember { mutableStateOf("") }
    var pageTokenInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("Business & Media") }

    LaunchedEffect(Unit) {
        viewModel.loginEvents.collect { success ->
            if (success) {
                onLoginSuccess()
            }
        }
    }

    val errorMessage by viewModel.errorMessage.collectAsState()

    val gradient = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            com.durani.aipi.ui.components.DuraniHeaderBar(
                subtitle = "Automated Facebook Page Manager & AI Studio"
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (!showManualForm) {
                GlassCard {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Connect Your Facebook Pages",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonPurple,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Manage multiple Facebook pages automatically, generate daily posts with Gemini AI, and schedule photo/video media.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                NeonButton(
                    text = "Sign In with Facebook SDK",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    onClick = {
                        if (activity != null) {
                            viewModel.loginWithSdk(activity, callbackManager)
                        } else {
                            viewModel.quickConnectDemoPage()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showManualForm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Connect via Page Access Token", color = NeonBlue)
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = { viewModel.quickConnectDemoPage() }
                ) {
                    Text("Quick Connect Demo Page", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
                }
            } else {
                GlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Manual Facebook Page Token",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonBlue
                        )

                        OutlinedTextField(
                            value = pageNameInput,
                            onValueChange = { pageNameInput = it },
                            label = { Text("Page Name (e.g. Durani Official)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pageIdInput,
                            onValueChange = { pageIdInput = it },
                            label = { Text("Page ID (Optional or Numeric ID)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pageTokenInput,
                            onValueChange = { pageTokenInput = it },
                            label = { Text("Page Access Token (EAAG...)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = categoryInput,
                            onValueChange = { categoryInput = it },
                            label = { Text("Page Category") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { showManualForm = false }) {
                                Text("Back")
                            }

                            NeonButton(
                                text = "Save & Connect Page",
                                onClick = {
                                    viewModel.connectManualPage(
                                        pageName = pageNameInput,
                                        pageId = pageIdInput,
                                        pageAccessToken = pageTokenInput,
                                        category = categoryInput
                                    )
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Durani AI π uses official Meta Graph APIs to keep your Facebook Pages secure.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }

        if (errorMessage != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                title = { Text("Facebook Connection Notice") },
                text = { Text(errorMessage ?: "") },
                confirmButton = {
                    androidx.compose.material3.Button(
                        onClick = {
                            viewModel.clearError()
                            showManualForm = true
                        }
                    ) {
                        Text("Connect via Access Token")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            viewModel.clearError()
                            viewModel.quickConnectDemoPage()
                        }
                    ) {
                        Text("Quick Connect Page")
                    }
                }
            )
        }
    }
}

