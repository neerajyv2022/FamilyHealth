package com.familyhealth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.familyhealth.data.repository.BootstrapResult

@Composable
fun BootstrapScreen(
    onReady: () -> Unit,
    onNeedsOnboarding: () -> Unit,
    onSignedOut: () -> Unit,
    vm: BootstrapViewModel = hiltViewModel(),
) {
    val result by vm.result.collectAsState()
    LaunchedEffect(result) {
        when (result) {
            BootstrapResult.Ready -> onReady()
            BootstrapResult.NeedsOnboarding -> onNeedsOnboarding()
            BootstrapResult.SignedOut -> onSignedOut()
            else -> Unit
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (result) {
            null -> CircularProgressIndicator()
            BootstrapResult.Offline -> {
                Text("You're offline. Connect and retry to restore your session.")
                Button(onClick = vm::retry) { Text("Retry") }
            }
            is BootstrapResult.Failed -> {
                Text("Couldn't check your account. Please try again.", color = MaterialTheme.colorScheme.error)
                Button(onClick = vm::retry) { Text("Retry") }
            }
            else -> CircularProgressIndicator()
        }
    }
}
