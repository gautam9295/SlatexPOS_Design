package com.slatex.pos.presentation.features.dashboard.summary

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.DateUtil.formatDate
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.SummaryRepo
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.summary.SummaryGroup
import com.slatex.pos.domain.dto.response.summary.SummaryItem
import com.slatex.pos.domain.dto.response.summary.SummaryListItem
import com.slatex.pos.domain.dto.response.summary.SummaryResponse
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommonSummaryViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val summaryRepo: SummaryRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommonSummaryUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CommonSummaryEvent>()
    val events = _events.asSharedFlow()

    fun onTabSelected(index: Int) {
        val safeIndex =
            index.coerceIn(0, (_uiState.value.groups.size - 1).coerceAtLeast(0))
        _uiState.update { it.copy(selectedTabIndex = safeIndex) }
    }

    fun onDateSelected(context: Context, date: String, isFromBranch: Boolean) {
        _uiState.update { it.copy(selectedDate = date) }
        getSummary(
            context,
            if (isFromBranch) 0 else myPrefs[MyPrefs.TERMINAL_ID, 0],
            formatDate(date)
        )
    }

    fun getSummary(context: Context, reqTerminalId: Int, fromDate: String) {
        viewModelScope.launch {
            if (!isOnline(context)) {
                sendError("No Internet Connection")
                return@launch
            }

            _uiState.update { it.copy(isLoading = true) }
            when (
                val result = summaryRepo.getSummary(
                    RequestParameters.getSummaryRequest(reqTerminalId, fromDate)
                )
            ) {

                is NetworkResponse.Success -> {
                    val groups =
                        result.data.result?.let { groupSummaryItems(it) } ?: emptyList()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            groups = groups,
                            selectedTabIndex = 0
                        )
                    }
                }

                is NetworkResponse.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendError(result.error.message.toString())
                }
            }
        }
    }


    private fun groupSummaryItems(result: SummaryResponse): List<SummaryGroup> {

        val properties = listOf(
            SummaryResponse::orderSummary,
            SummaryResponse::paymentHistory,
            SummaryResponse::orderTypeHistory,
            SummaryResponse::cashDrawerHistory,
            SummaryResponse::openOrderTypeHistory,
            SummaryResponse::refundHistory
        )

        val output = mutableListOf<SummaryGroup>()
        val cashVaultEntries = mutableListOf<List<SummaryItem.KeyValue>>()
        val orderTypeSummaryEntries = mutableListOf<List<SummaryItem.KeyValue>>()



        properties.forEach { property ->
            val block = property.get(result) ?: return@forEach

            val title = try {
                val field = block.javaClass.getDeclaredField("title")
                field.isAccessible = true
                field.get(block) as? String ?: "No Title"
            } catch (e: Exception) {
                "No Title"
            }

            val listField = try {
                val f = block.javaClass.getDeclaredField("list")
                f.isAccessible = true
                f.get(block)
            } catch (e: Exception) {
                null
            }

            if (listField !is List<*> || listField.isEmpty()) return@forEach

            /** ---------------- CASH VAULT SUMMARY ---------------- */
            if (title.equals("CashVault Summary", true)) {

                val rows = listField.filterIsInstance<Map<String, Any>>()
                if (rows.size <= 1) return@forEach

                output.add(SummaryGroup(title = title, items = emptyList()))

                val headerRow = rows.first()
                val dataRows = rows.drop(1)

                dataRows.forEach { row ->
                    val entry = mutableListOf<SummaryItem.KeyValue>()

                    row.forEach { (key, value) ->
                        val displayKey = headerRow[key]?.toString().orEmpty()
                        val displayValue = value.toString()

                        if (displayKey.isNotBlank() && displayValue.isNotBlank()) {
                            entry.add(SummaryItem.KeyValue(displayKey, displayValue))
                        }
                    }

                    if (entry.isNotEmpty()) {
                        cashVaultEntries.add(entry)
                    }
                }

                return@forEach
            }

            /** ---------------- ORDER TYPE SUMMARY ---------------- */
            if (title.equals("Order Type Summary", true)) {

                val rows = listField.filterIsInstance<Map<String, Any>>()
                if (rows.size <= 1) return@forEach

                output.add(SummaryGroup(title = title, items = emptyList()))

                val headerRow = rows.first()
                val dataRows = rows.drop(1)

                dataRows.forEach { row ->
                    val entry = mutableListOf<SummaryItem.KeyValue>()

                    row.forEach { (key, value) ->
                        val displayKey = headerRow[key]?.toString().orEmpty()
                        val displayValue = value.toString()

                        if (displayKey.isNotBlank() && displayValue.isNotBlank()) {
                            entry.add(SummaryItem.KeyValue(displayKey, displayValue))
                        }
                    }

                    if (entry.isNotEmpty()) {
                        orderTypeSummaryEntries.add(entry)
                    }
                }

                return@forEach
            }

            /** ---------------- NORMAL GROUPS ---------------- */
            val keyValues = mutableListOf<SummaryItem.KeyValue>()

            when (listField.first()) {

                is SummaryListItem -> {
                    listField.filterIsInstance<SummaryListItem>().forEach {
                        if (!it.title.isNullOrBlank() && !it.value.isNullOrBlank()) {
                            val valueWithCurrency =
                                if (
                                    title.equals("All Summary", true) ||
                                    title.equals("Payment Summary", true) ||
                                    title.equals("Refund Summary", true)
                                ) it.value else it.value

                            keyValues.add(
                                SummaryItem.KeyValue(
                                    "${it.title} : ",
                                    valueWithCurrency
                                )
                            )
                        }
                    }
                }

                is Map<*, *> -> {
                    val rows = listField.filterIsInstance<Map<String, Any>>()
                    if (rows.isEmpty()) return@forEach

                    val headerRow = rows.first()
                    val dataRows = rows.drop(1)

                    dataRows.forEach { row ->

                        /** PAYMENT & REFUND SUMMARY */
                        if (
                            title.equals("Payment Summary", true) ||
                            title.equals("Refund Summary", true)
                        ) {
                            val key = row["payment_mode"]?.toString().orEmpty()
                            val value = row["sale"]?.toString().orEmpty()

                            if (key.isNotBlank() && value.isNotBlank()) {
                                keyValues.add(
                                    SummaryItem.KeyValue(
                                        key,
                                        value
                                    )
                                )
                            }
                            return@forEach
                        }

                        /** DEFAULT */
                        row.forEach { (k, v) ->
                            val displayKey = headerRow[k]?.toString().orEmpty()
                            val rawValue = v.toString()

                            val displayValue =
                                if (title.equals("All Summary", true))
                                    rawValue
                                else rawValue

                            if (displayKey.isNotBlank() && displayValue.isNotBlank()) {
                                keyValues.add(
                                    SummaryItem.KeyValue(
                                        "$displayKey : ",
                                        displayValue
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (keyValues.isNotEmpty()) {
                output.add(SummaryGroup(title = title, items = keyValues))
            }
        }

        _uiState.update {
            it.copy(
                orderTypeSummaryEntries = orderTypeSummaryEntries,
                cashVaultEntries = cashVaultEntries
            )
        }

        return output
    }


    private fun sendError(msg: String) {
        viewModelScope.launch {
            _events.emit(
                CommonSummaryEvent.ShowSnackbar(
                    SnackbarVisualsCustom(message = msg)
                )
            )
        }
    }


    fun onPrintClick() {
        val state = _uiState.value

        val printableTabs = state.groups.mapNotNull { group ->
            when {
                group.title.equals("CashVault Summary", true) ->
                    if (state.cashVaultEntries.isNotEmpty()) group.title else null

                group.title.equals("Order Type Summary", true) ->
                    if (state.orderTypeSummaryEntries.isNotEmpty()) group.title else null

                else ->
                    if (group.items.isNotEmpty()) group.title else null
            }
        }

        _uiState.update {
            it.copy(
                showPrintDialog = true,
                selectedPrintTabs = printableTabs.firstOrNull()?.let { setOf(it) } ?: emptySet()
            )
        }
    }


    fun onDismissPrintDialog() {
        _uiState.update { it.copy(showPrintDialog = false) }
    }

    fun onPrintTabToggle(title: String) {
        _uiState.update { state ->
            val updated = state.selectedPrintTabs.toMutableSet()
            if (updated.contains(title)) {
                updated.remove(title)
            } else {
                updated.add(title)
            }
            state.copy(selectedPrintTabs = updated)
        }
    }

    fun onConfirmPrint(summaryTitle: String) {
        val state = _uiState.value
        val filteredItems = mutableListOf<SummaryItem>()
        state.selectedPrintTabs.forEach { title ->

            // 🔹 Add Header
            filteredItems.add(SummaryItem.Header(title = title))

            val itemsForTab: List<SummaryItem> = when {
                title.equals("CashVault Summary", true) -> {
                    state.cashVaultEntries.flatten()
                }

                title.equals("Order Type Summary", true) -> {
                    state.orderTypeSummaryEntries.flatten()
                }

                else -> {
                    state.groups
                        .firstOrNull { it.title == title }
                        ?.items
                        .orEmpty()
                }
            }

            // 🔹 Add only KeyValue items
            filteredItems.addAll(
                itemsForTab.filterIsInstance<SummaryItem.KeyValue>()
            )
        }
        viewModelScope.launch {
            for (i in 0 until summaryRepo.allInvoicePrintersList.size) {
                summaryRepo.printData(
                    printerExtraData = summaryRepo.allInvoicePrintersList[i],
                    summaryTitle = summaryTitle,
                    summarySelectedDate = state.selectedDate,
                    allSummary = filteredItems
                )
            }
        }

        onDismissPrintDialog()
    }


}

