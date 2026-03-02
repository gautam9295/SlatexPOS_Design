package com.brine.printer.model.extra

import com.brine.printer.model.ticket.FontSize
import com.brine.printer.model.ticket.PaperSize

data class LineConfig(
    val totalTextLength: Int,
    val leftSpace: Int,
    val totalTextLengthRemaining: Int
)

object LineCalculation {
    private val configMap: MutableMap<String, LineConfig> = mutableMapOf()

    private val configStack: ThreadLocal<LineConfig> = ThreadLocal<LineConfig>()
        .apply {
            set(
                LineConfig(
                    totalTextLength = PaperSize.PAPER_SIZE_LARGE.paperSize,
                    leftSpace = 3,
                    totalTextLengthRemaining = PaperSize.PAPER_SIZE_LARGE.paperSize - 3
                )
            )
        }

    fun setCharacterSizeAsPerPageSize(
        currentPrinter: PrinterExtraData,
        fontSize: FontSize? = FontSize.FONT_SIZE_SMALL
    ): LineConfig {
        val ip = currentPrinter.ipAddress ?: "default"
        val pageSize = currentPrinter.printerPageName?.toIntOrNull() ?: 3

        val paperSize = when (pageSize) {
            2 -> PaperSize.PAPER_SIZE_SMALL
            3 -> PaperSize.PAPER_SIZE_MEDIUM
            else -> PaperSize.PAPER_SIZE_LARGE
        }

        val isSmallOrModerate = fontSize == FontSize.FONT_SIZE_SMALL || fontSize == FontSize.FONT_SIZE_MODERATE
        val totalTextLength = if (isSmallOrModerate) paperSize.paperSize else paperSize.paperSize / 2
        val leftSpace = if (isSmallOrModerate) 3 else 2
        val totalTextLengthRemaining = totalTextLength - leftSpace

        val config = LineConfig(totalTextLength, leftSpace, totalTextLengthRemaining)
        configMap[ip] = config
        configStack.set(config) // 💡 This ensures isolation

        return config
    }

    val totalTextLength: Int get() = configStack.get()?.totalTextLength ?: PaperSize.PAPER_SIZE_LARGE.paperSize
    val leftSpace: Int get() = configStack.get()?.leftSpace ?: 3
    val totalTextLengthRemaining: Int get() = configStack.get()?.totalTextLengthRemaining ?: (PaperSize.PAPER_SIZE_LARGE.paperSize - 3)

    fun getConfig(ip: String): LineConfig? = configMap[ip]
}


/*
object LineCalculation {

    var totalTextLength = PaperSize.PAPER_SIZE_LARGE.paperSize
    var leftSpace = 3
    var totalTextLengthRemaining = totalTextLength - leftSpace

    fun setCharacterSizeAsPerPageSize(
        currentPrinter: PrinterExtraData,
        fontSize: FontSize? = FontSize.FONT_SIZE_SMALL
    ) {
        val pageSize = currentPrinter.printerPageName?.toIntOrNull() ?: 3

        val paperSize = when (pageSize) {
            2 -> PaperSize.PAPER_SIZE_SMALL
            3 -> PaperSize.PAPER_SIZE_MEDIUM
            else -> PaperSize.PAPER_SIZE_LARGE
        }

        val isSmallOrModerate = fontSize == FontSize.FONT_SIZE_SMALL || fontSize == FontSize.FONT_SIZE_MODERATE
        totalTextLength = if (isSmallOrModerate) paperSize.paperSize else paperSize.paperSize / 2

        leftSpace = if (isSmallOrModerate) 3 else 2
        totalTextLengthRemaining = totalTextLength - leftSpace
    }

}*/
