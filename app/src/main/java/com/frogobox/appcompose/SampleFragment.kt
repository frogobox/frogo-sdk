package com.frogobox.appcompose

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.frogobox.compose.util.ObserveAsEvents
import com.frogobox.compose.view.FrogoComposeFragment
import com.frogobox.composeui.theme.FrogoTheme

class SampleFragment : FrogoComposeFragment() {

    @Composable
    override fun SetupCompose() {
        val vm: SampleViewModel = viewModel()
        val state by vm.uiState.collectAsStateWithLifecycle()
        val currentContext = LocalContext.current

        ObserveAsEvents(vm.uiEffect) { effect ->
            when (effect) {
                is SampleUiEffect.ShowToast -> {
                    Toast.makeText(currentContext, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        FrogoTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Sample Fragment Compose", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = state.description, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Counter: ${state.counter}", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { vm.incrementCounter() }) {
                        Text("Increment Counter")
                    }
                }
            }
        }
    }
}
