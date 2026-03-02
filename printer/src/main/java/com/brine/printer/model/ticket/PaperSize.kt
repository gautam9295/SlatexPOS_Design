package com.brine.printer.model.ticket

import com.epson.epos2.printer.Printer

/**
 * enum class PaperSize contains different Page size before printer write text
 *
 * @property paperSize
 */
@Suppress("unused")
enum class PaperSize(var paperSize: Int) {
    PAPER_SIZE_SMALL(32),
    PAPER_SIZE_MEDIUM(42),
    PAPER_SIZE_LARGE(48),
}
