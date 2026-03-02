package com.brine.printer.model.ticket

import com.brine.printer.model.extra.LineCalculation

/**
 * StyleLine defines the whole style of [StringLine] before its string value is written by printer writer
 *
 * @param alignStyle : define text alignment
 * @param fontStyle : define text font
 * @param textWidth : define text width
 * @param textHeight : define text height
 * @param textStyle : define text style , bold etc.
 */
data class StyleLine(
    var extraLeftSpace : Int = LineCalculation.leftSpace,
    var alignStyle: AlignStyle = AlignStyle.CENTER,
    var fontStyle: FontStyle? = null,
    var fontSize: FontSize = FontSize.FONT_SIZE_SMALL,
    var textStyle: TextStyle = TextStyle(),
    var paperSize: PaperSize = PaperSize.PAPER_SIZE_LARGE,
    var isForSameLine : Boolean = false,
    var isForQr : Boolean = false
)
