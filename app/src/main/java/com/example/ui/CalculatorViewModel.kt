package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationHistory
import com.example.data.HistoryRepository
import com.example.utils.ExpressionEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class CalculatorViewModel(private val repository: HistoryRepository) : ViewModel() {

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _result = MutableStateFlow("")
    val result: StateFlow<String> = _result.asStateFlow()

    val history: StateFlow<List<CalculationHistory>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> append(action.number)
            is CalculatorAction.Operator -> append(action.operator)
            is CalculatorAction.Function -> append("${action.func}(")
            is CalculatorAction.Clear -> clear()
            is CalculatorAction.Delete -> delete()
            is CalculatorAction.Calculate -> calculate()
            is CalculatorAction.ClearHistory -> clearHistory()
        }
    }

    private fun append(char: String) {
        _expression.value += char
    }

    private fun clear() {
        _expression.value = ""
        _result.value = ""
    }

    private fun delete() {
        if (_expression.value.isNotEmpty()) {
            _expression.value = _expression.value.dropLast(1)
        }
    }

    private fun calculate() {
        if (_expression.value.isBlank()) return
        try {
            val evalResult = ExpressionEvaluator.evaluate(_expression.value)
            val formattedResult = DecimalFormat("0.######").format(evalResult)
            _result.value = formattedResult
            
            viewModelScope.launch {
                repository.insert(CalculationHistory(expression = _expression.value, result = formattedResult))
            }
        } catch (e: Exception) {
            _result.value = "Error"
        }
    }
    
    private fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}

sealed class CalculatorAction {
    data class Number(val number: String) : CalculatorAction()
    data class Operator(val operator: String) : CalculatorAction()
    data class Function(val func: String) : CalculatorAction()
    object Clear : CalculatorAction()
    object Delete : CalculatorAction()
    object Calculate : CalculatorAction()
    object ClearHistory: CalculatorAction()
}
