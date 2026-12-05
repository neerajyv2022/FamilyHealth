package com.familyhealth.ui.entry.bp

import com.familyhealth.data.repository.BpRepository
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
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verify

@OptIn(ExperimentalCoroutinesApi::class)
class BpEntryViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: BpRepository
    private lateinit var viewModel: BpEntryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = mock(BpRepository::class.java)
        viewModel = BpEntryViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun systolicAndDiastolicChangesValidateRanges() {
        viewModel.onSystolicChange("59")
        assertNotNull(viewModel.state.value.systolicError)
        viewModel.onSystolicChange("60")
        assertEquals(null, viewModel.state.value.systolicError)

        viewModel.onDiastolicChange("151")
        assertNotNull(viewModel.state.value.diastolicError)
        viewModel.onDiastolicChange("150")
        assertEquals(null, viewModel.state.value.diastolicError)
    }

    @Test
    fun saveRejectsInvalidValuesWithoutCallingRepository() {
        viewModel.onSystolicChange("251")
        viewModel.onDiastolicChange("80")

        viewModel.save("subject-1")

        assertNotNull(viewModel.state.value.systolicError)
        assertFalse(viewModel.state.value.loading)
        verifyNoInteractions(repository)
    }

    @Test
    fun saveSendsReadingAndMarksStateSaved() = runTest(dispatcher) {
        viewModel.onSystolicChange("120")
        viewModel.onDiastolicChange("80")
        viewModel.onPulseChange("72")
        viewModel.onNoteChange("Evening")
        viewModel.onTsChange(1234L)

        viewModel.save("subject-1")
        runCurrent()

        assertTrue(viewModel.state.value.saved)
        assertFalse(viewModel.state.value.loading)
        verify(repository).add("subject-1", 1234L, 120, 80, 72, null, null, null, "Evening")
    }
}
