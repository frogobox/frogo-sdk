package com.frogobox.sdk.view

import com.frogobox.sdk.test.MainDispatcherRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

data class TestState(val count: Int = 0)
sealed interface TestEffect {
    data class ShowToast(val message: String) : TestEffect
}

class SampleStateViewModel : FrogoStateViewModel<TestState, TestEffect>(TestState()) {
    fun increment() {
        updateState { copy(count = count + 1) }
    }

    fun triggerEffect(message: String) {
        emitEffect(TestEffect.ShowToast(message))
    }

    fun triggerTryEffect(message: String): Boolean {
        return tryEmitEffect(TestEffect.ShowToast(message))
    }
}

class FrogoStateViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun testInitialState() {
        val viewModel = SampleStateViewModel()
        assertEquals(0, viewModel.uiState.value.count)
    }

    @Test
    fun testAtomicStateUpdate() {
        val viewModel = SampleStateViewModel()
        viewModel.increment()
        assertEquals(1, viewModel.uiState.value.count)
    }

    @Test
    fun testConcurrentStateUpdates() = runTest {
        val viewModel = SampleStateViewModel()
        val totalUpdates = 100

        val deferreds = (1..totalUpdates).map {
            async(Dispatchers.Default) {
                viewModel.increment()
            }
        }
        deferreds.awaitAll()

        assertEquals(totalUpdates, viewModel.uiState.value.count)
    }

    @Test
    fun testTryEmitEffect() {
        val viewModel = SampleStateViewModel()
        val success = viewModel.triggerTryEffect("Hello")
        assertTrue(success)
    }

    @Test
    fun testEmitEffectDeliversViaUiEffect() = runTest {
        val viewModel = SampleStateViewModel()
        viewModel.triggerEffect("Hello Effect")
        val delivered = viewModel.uiEffect.first()
        assertEquals(TestEffect.ShowToast("Hello Effect"), delivered)
    }
}
