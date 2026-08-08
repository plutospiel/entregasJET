package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DriverSummary
import com.example.data.OverallSummary
import com.example.data.SampleData
import com.example.data.SpreadsheetParser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _rawText = MutableStateFlow("")
    val rawText: StateFlow<String> = _rawText.asStateFlow()

    private val _customMappings = MutableStateFlow<Map<String, String>>(emptyMap())
    val customMappings: StateFlow<Map<String, String>> = _customMappings.asStateFlow()

    private val _driverSummaries = MutableStateFlow<List<DriverSummary>>(emptyList())
    val driverSummaries: StateFlow<List<DriverSummary>> = _driverSummaries.asStateFlow()

    private val _overallSummary = MutableStateFlow(
        OverallSummary(0, 0, 0, 0, 0.0)
    )
    val overallSummary: StateFlow<OverallSummary> = _overallSummary.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    init {
        // Pre-load sample data for immediate demo/usability
        _rawText.value = SampleData.SAMPLE_SPREADSHEET
        processData()
    }

    fun updateRawText(text: String) {
        _rawText.value = text
    }

    fun pasteFromClipboard(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipData: ClipData? = clipboard?.primaryClip
        if (clipData != null && clipData.itemCount > 0) {
            val pasted = clipData.getItemAt(0).coerceToText(context).toString()
            if (pasted.isNotBlank()) {
                _rawText.value = pasted
                processData()
                emitToast("Dados colados com sucesso!")
            } else {
                emitToast("Área de transferência está vazia!")
            }
        } else {
            emitToast("Nenhum dado encontrado na área de transferência!")
        }
    }

    fun clearText() {
        _rawText.value = ""
        _driverSummaries.value = emptyList()
        _overallSummary.value = OverallSummary(0, 0, 0, 0, 0.0)
        emitToast("Dados limpos")
    }

    fun loadSampleData() {
        _rawText.value = SampleData.SAMPLE_SPREADSHEET
        processData()
        emitToast("Exemplo de planilha carregado!")
    }

    fun addCustomMapping(driverFullName: String, vulgo: String) {
        if (driverFullName.isBlank() || vulgo.isBlank()) return
        val updated = _customMappings.value.toMutableMap()
        updated[driverFullName.trim()] = vulgo.trim().uppercase()
        _customMappings.value = updated
        processData()
        emitToast("Mapeamento salvo: $vulgo")
    }

    fun removeCustomMapping(driverFullName: String) {
        val updated = _customMappings.value.toMutableMap()
        updated.remove(driverFullName)
        _customMappings.value = updated
        processData()
    }

    fun processData() {
        val parsed = SpreadsheetParser.parsePastedData(_rawText.value, _customMappings.value)
        _driverSummaries.value = parsed
        _overallSummary.value = SpreadsheetParser.computeOverallSummary(parsed)
    }

    fun copyResultsToClipboard(context: Context) {
        val summaryText = formatSummaryForSharing()
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText("Entregas Resultado", summaryText)
        clipboard?.setPrimaryClip(clip)
        emitToast("Resultado copiado para a área de transferência!")
    }

    fun formatSummaryForSharing(): String {
        val list = _driverSummaries.value
        val overall = _overallSummary.value
        val sb = StringBuilder()
        sb.appendLine("*ENTREGAS EM TEMPO REAL*")
        sb.appendLine("----------------------------------------")
        sb.appendLine("MOTORISTA | TOTAL | OK | FALTAM | % OK")
        sb.appendLine("----------------------------------------")
        for (item in list) {
            sb.appendLine("${item.vulgo} | ${item.total} | ${item.ok} | ${item.faltam} | ${item.percentOkFormatted}")
        }
        sb.appendLine("----------------------------------------")
        sb.appendLine("TOTAL GERAL: ${overall.totalDeliveries} | OK: ${overall.totalOk} | FALTAM: ${overall.totalFaltam} | % OK: ${overall.percentOkFormatted}")
        return sb.toString()
    }

    private fun emitToast(message: String) {
        viewModelScope.launch {
            _toastEvent.emit(message)
        }
    }
}
