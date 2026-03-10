package com.farmenegse.mensefa.ui.screens.flocks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FlocksUiState(
    val flocks: List<FlockEntity> = emptyList(),
    val birds: List<BirdEntity> = emptyList(),
    val selectedFlock: FlockEntity? = null,
    val showAddFlockDialog: Boolean = false,
    val showAddBirdDialog: Boolean = false,
    val isLoading: Boolean = false
)

class FlocksViewModel(
    private val app: FarmManagerApplication
) : ViewModel() {

    private val _state = MutableStateFlow(FlocksUiState())
    val state: StateFlow<FlocksUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.flockRepository.getAllFlocks().collect { flocks ->
                _state.update { it.copy(flocks = flocks) }
            }
        }
    }

    fun loadFlockDetail(flockId: Long) {
        viewModelScope.launch {
            val flock = app.flockRepository.getFlockById(flockId)
            _state.update { it.copy(selectedFlock = flock) }
            app.flockRepository.getBirdsForFlock(flockId).collect { birds ->
                _state.update { it.copy(birds = birds) }
            }
        }
    }

    fun addFlock(name: String, type: String, count: Int, breed: String, ageWeeks: Int, coopId: Long?, notes: String) {
        viewModelScope.launch {
            val flock = FlockEntity(
                name = name, type = type, count = count, breed = breed,
                ageWeeks = ageWeeks, coopId = coopId, notes = notes
            )
            val id = app.flockRepository.addFlock(flock)
            app.farmLogRepository.addLog(FarmLogEntity(
                type = FarmLogType.ADD_BIRD,
                description = "Added flock '$name' with $count birds",
                relatedId = id, relatedType = "FLOCK"
            ))
            _state.update { it.copy(showAddFlockDialog = false) }
        }
    }

    fun updateFlock(flock: FlockEntity) {
        viewModelScope.launch { app.flockRepository.updateFlock(flock) }
    }

    fun deleteFlock(flock: FlockEntity) {
        viewModelScope.launch {
            app.flockRepository.deleteFlock(flock)
            app.farmLogRepository.addLog(FarmLogEntity(
                type = FarmLogType.REMOVE_BIRD,
                description = "Removed flock '${flock.name}'"
            ))
        }
    }

    fun addBird(flockId: Long, tagId: String, weightGrams: Float, birthDate: Long, breed: String, notes: String) {
        viewModelScope.launch {
            val bird = BirdEntity(flockId = flockId, tagId = tagId, weightGrams = weightGrams, birthDate = birthDate, breed = breed, notes = notes)
            app.flockRepository.addBird(bird)
            _state.update { it.copy(showAddBirdDialog = false) }
        }
    }

    fun deleteBird(bird: BirdEntity) {
        viewModelScope.launch { app.flockRepository.deleteBird(bird) }
    }

    fun showAddFlockDialog() = _state.update { it.copy(showAddFlockDialog = true) }
    fun hideAddFlockDialog() = _state.update { it.copy(showAddFlockDialog = false) }
    fun showAddBirdDialog() = _state.update { it.copy(showAddBirdDialog = true) }
    fun hideAddBirdDialog() = _state.update { it.copy(showAddBirdDialog = false) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FlocksViewModel(FarmManagerApplication.instance) as T
        }
    }
}
