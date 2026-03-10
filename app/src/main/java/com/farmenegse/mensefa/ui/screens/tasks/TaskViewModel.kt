package com.farmenegse.mensefa.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TaskUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val showCompleted: Boolean = false,
    val showAddDialog: Boolean = false,
    val filterCategory: String = "ALL"
)

class TaskViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(TaskUiState())
    val state: StateFlow<TaskUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.taskRepository.getAllTasks().collect { tasks ->
                _state.update { it.copy(tasks = tasks) }
            }
        }
    }

    fun addTask(title: String, description: String, category: String, dueDate: Long, isRecurring: Boolean, recurInterval: Int, priority: String) {
        viewModelScope.launch {
            val task = TaskEntity(
                title = title, description = description, category = category,
                dueDate = dueDate, isRecurring = isRecurring, recurIntervalDays = recurInterval,
                priority = priority
            )
            app.taskRepository.addTask(task)
            _state.update { it.copy(showAddDialog = false) }
        }
    }

    fun toggleComplete(task: TaskEntity) {
        viewModelScope.launch {
            app.taskRepository.toggleComplete(task)
            if (!task.isCompleted && task.isRecurring) {
                val nextDue = task.dueDate + task.recurIntervalDays * 24L * 60 * 60 * 1000
                app.taskRepository.addTask(task.copy(id = 0, dueDate = nextDue, isCompleted = false))
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { app.taskRepository.deleteTask(task) }
    }

    fun filteredTasks(): List<TaskEntity> {
        val s = _state.value
        var list = s.tasks
        if (!s.showCompleted) list = list.filter { !it.isCompleted }
        if (s.filterCategory != "ALL") list = list.filter { it.category == s.filterCategory }
        return list.sortedWith(compareBy({ it.isCompleted }, { it.dueDate }))
    }

    fun toggleShowCompleted() = _state.update { it.copy(showCompleted = !it.showCompleted) }
    fun setFilterCategory(cat: String) = _state.update { it.copy(filterCategory = cat) }
    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TaskViewModel(FarmManagerApplication.instance) as T
        }
    }
}
