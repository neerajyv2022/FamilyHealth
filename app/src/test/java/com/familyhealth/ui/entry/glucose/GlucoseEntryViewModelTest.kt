package com.familyhealth.ui.entry.glucose

import com.familyhealth.data.repository.GlucoseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

@OptIn(ExperimentalCoroutinesApi::class)
class GlucoseEntryViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: GlucoseRepository
    private lateinit var viewModel: GlucoseEntryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = mock(GlucoseRepository::class.java)
        viewModel = GlucoseEntryViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun valueChangesValidateRange() {
        viewModel.onValueChange("9.9")
        assertNotNull(viewModel.state.value.valueError)
        viewModel.onValueChange("10")
        assertEquals(null, viewModel.state.value.valueError)
        viewModel.onValueChange("600.1")
        assertNotNull(viewModel.state.value.valueError)
    }

    @Test
    fun saveRequiresValidValueAndMealContext() {
        viewModel.onValueChange("100")

        viewModel.save("subject-1")

        assertEquals("Meal context is required", viewModel.state.value.error)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun saveSendsReadingAndMarksStateSaved() = runTest(dispatcher) {
        viewModel.onValueChange("105.5")
        viewModel.onMealContextChange("fasting")
        viewModel.onNoteChange("Morning")
        viewModel.onTsChange(5678L)

        viewModel.save("subject-2")
        runCurrent()

        assertTrue(viewModel.state.value.saved)
        assertFalse(viewModel.state.value.loading)
        verify(repository).add("subject-2", 5678L, 105.5f, "fasting", null, "Morning")
    }
}
