package com.slatex.pos.presentation.features.dashboard.home.failed_print

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.GsonUtils
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.print.FailPrintRepo
import com.slatex.pos.domain.dto.print.PrintJobEntity
import com.slatex.pos.domain.dto.print.PrintJobStatus
import com.slatex.pos.domain.dto.print.PrintJobType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.features.dashboard.home.failed_print.dto.FailedPrintUiState
import com.slatex.pos.presentation.features.dashboard.home.failed_print.dto.PrintListItemDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.TimeZone
import javax.inject.Inject

@HiltViewModel
@Stable
class FailedPrintViewModel @Inject constructor(
    private val myPrefs: MyPrefs,
    private val repository: FailPrintRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(FailedPrintUiState())
    val uiState = _uiState.asStateFlow()

    private val currentList = mutableListOf<PrintJobEntity>()
    private val pattern by lazy {
        myPrefs[MyPrefs.androidDisplayDate, ""].takeIf { it.isNotEmpty() }
            ?: DateUtil.SERVER_TIMESTAMP
    }


    init {
        viewModelScope.launch {
            repository.getFailPrinterList().collect { list ->
                currentList.clear()
                currentList.addAll(list)
                val updatedList = list.map { singleItem ->
                    val allOrderData =
                        if (singleItem.type == PrintJobType.KOT || singleItem.type == PrintJobType.INVOICE && !singleItem.allOrderData.isNullOrEmpty()) {
                            GsonUtils.fromJson<AllOrderData>(singleItem.allOrderData!!)
                        } else null
                    val date = singleItem.createdAt
                        .takeIf { it > 0 }
                        ?.let { timestamp ->
                            val timeZoneId = myPrefs[MyPrefs.TIME_ZONE, TimeZone.getDefault().id]
                            DateUtil.formatTimestamp(timestamp, pattern, timeZoneId)
                        } ?: "-"

                    PrintListItemDto(
                        id = singleItem.id,
                        printerName = singleItem.printerDetail.printerName ?: "-",
                        type = singleItem.type.name,
                        ticket = allOrderData?.ticketNo.takeIf { !it.isNullOrEmpty() } ?: "-",
                        invoice = allOrderData?.invoiceNo.takeIf { !it.isNullOrEmpty() } ?: "-",
                        date = date
                    )
                }
                _uiState.update {
                    it.copy(
                        itemList = updatedList
                    )
                }
            }
        }
    }

    fun printItem(id: Long) {
        viewModelScope.launch {
            val processingJob =
                currentList.firstOrNull { it.id == id }?.copy(status = PrintJobStatus.PENDING)
            if (processingJob != null) {
                repository.updatePrintJobStatus(processingJob)
            }
        }
    }

    fun clearItem(id: Long) {
        viewModelScope.launch {
            val processingJob = currentList.firstOrNull { it.id == id }
            if (processingJob != null) {
                repository.deletePrintJobById(id)
            }
        }
    }

    fun showItemInfo(id: Long) {
        viewModelScope.launch {
            val processingJob = currentList.firstOrNull { it.id == id }
            if (processingJob != null) {
                val allOrderData = if (!processingJob.allOrderData.isNullOrEmpty()) {
                    GsonUtils.fromJson<AllOrderData>(processingJob.allOrderData)
                } else null
                if (allOrderData != null) {
                    _uiState.update {
                        it.copy(
                            showItemInfoDialog = true,
                            allOrderDataForInfoDialog = allOrderData
                        )
                    }
                }
            }
        }
    }

    fun dismissItemInfoDialog() {
        _uiState.update {
            it.copy(
                showItemInfoDialog = false,
                allOrderDataForInfoDialog = null
            )
        }
    }

    fun onClearAllClick() {
        viewModelScope.launch {
            repository.deletedAllFailedPrint()
            _uiState.update {
                it.copy(
                    itemList = emptyList()
                )
            }
        }
    }

    fun onRetryAllClick() {
        viewModelScope.launch {
            repository.retryAllFailedPrints()
            _uiState.update {
                it.copy(
                    itemList = emptyList()
                )
            }
        }
    }
}