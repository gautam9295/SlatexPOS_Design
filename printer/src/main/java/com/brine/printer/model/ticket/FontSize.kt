package com.brine.printer.model.ticket

import com.epson.epos2.printer.Printer

/**
 * enum class FontSize contains different Font size before printer write text
 *
 * @property FontSize
 */
@Suppress("unused")
enum class FontSize {
    FONT_SIZE_SMALL, //Default size
    FONT_SIZE_MODERATE, //Wide but not tall
    FONT_SIZE_MEDIUM, //Tall but not wide
    FONT_SIZE_LARGE, //Both wide and tall
}
