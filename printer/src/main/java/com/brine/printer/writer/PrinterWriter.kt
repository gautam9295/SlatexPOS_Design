package com.brine.printer.writer

import android.util.Log
import com.brine.printer.model.PrinterLogInfo
import com.brine.printer.model.error.PrinterError
import com.brine.printer.model.error.PrinterException
import com.brine.printer.model.extra.LineCalculation
import com.brine.printer.model.ticket.AlignStyle
import com.brine.printer.model.ticket.FeedCutLine
import com.brine.printer.model.ticket.FeedLine
import com.brine.printer.model.ticket.FontSize
import com.brine.printer.model.ticket.ImageLine
import com.brine.printer.model.ticket.OpenCashDrawer
import com.brine.printer.model.ticket.PaperSize
import com.brine.printer.model.ticket.StringLine
import com.brine.printer.model.ticket.StringLineKeyValue
import com.brine.printer.model.ticket.StyleLine
import com.brine.printer.model.ticket.TicketData
import com.brine.printer.utils.log.Logger
import com.brine.printer.utils.log.LoggerExtraArgument
import com.epson.epos2.Epos2Exception
import com.epson.epos2.printer.Printer

/**
 * PrinterWriter class give the possibility to write ticket data sent by caller app
 * it will apply the style defined inside each line and write the line or image (a line can be also a feed line or cut  feed)
 *
 * @property printer
 */
open class PrinterWriter(val printer: Printer?, private val listener: PrinterWriterListener) {

    private var logger: Logger = Logger(PrinterWriter::class.java.simpleName)

    private val logPrintData = true
    fun logData(message: String, gravity: AlignStyle = AlignStyle.LEFT) {
        val innerWidth = LineCalculation.totalTextLength // Space between borders

        // Split message by line and process each line
        val lines = message.split("\n")
        lines.forEach { lineRaw ->
            val line = lineRaw.trim()
            val trimmed = if (line.length > innerWidth) line.take(innerWidth) else line

            val padded = when (gravity) {
                AlignStyle.CENTER -> {
                    val space = innerWidth - trimmed.length
                    val left = space / 2
                    val right = space - left
                    " ".repeat(left) + trimmed + " ".repeat(right)
                }

                AlignStyle.RIGHT -> trimmed.padStart(innerWidth)
                AlignStyle.LEFT -> trimmed.padEnd(innerWidth)
            }

            val boxedLine = "|$padded|"
            if (logPrintData) Log.i("PrinterWriter", boxedLine)
        }
    }


    fun writeData(ticketData: TicketData) {
        try {
            printer?.clearCommandBuffer()
            logData("-".repeat(LineCalculation.totalTextLength), AlignStyle.CENTER)
            for (ticketLine in ticketData.ticketLineList) {
                when (ticketLine) {
                    is StringLine -> writeStringLine(ticketLine)
                    is StringLineKeyValue -> writeStringLine(ticketLine)
                    is ImageLine -> writeImageLine(ticketLine)
                    is FeedLine -> writeFeedLine(ticketLine)
                    is FeedCutLine -> writeFeedCutLine()
                    is OpenCashDrawer -> openCashDrawer()
                }
            }
            logData("-".repeat(LineCalculation.totalTextLength), AlignStyle.CENTER)
        } catch (epos2Exception: Epos2Exception) {
            val printerError = PrinterError.getPrinterException(epos2Exception.errorStatus)
            val printerExceptionBuilder = PrinterException.PrinterExceptionBuilder()
            val printerException = printerExceptionBuilder.withPrinterError(printerError).build()
            printer?.clearCommandBuffer()
            val printerLogInfo = PrinterLogInfo(printerException = printerException)
            logger.e(
                printerLogInfo,
                loggerExtraArg = arrayOf(LoggerExtraArgument("method-name", "writeData"))
            )
            listener.onFailureWriteData(printerException)
        } catch (exception: Exception) {
            val printerExceptionBuilder = PrinterException.PrinterExceptionBuilder()
            val printerException =
                printerExceptionBuilder.withPrinterError(errorMessage = exception.message).build()
            printer?.clearCommandBuffer()
            val printerLogInfo = PrinterLogInfo(printerException = printerException)
            logger.e(
                printerLogInfo,
                loggerExtraArg = arrayOf(LoggerExtraArgument("method-name", "writeData"))
            )
            listener.onFailureWriteData(printerException)
        }
    }

    @Throws(Exception::class)
    fun writeImageLine(imageLine: ImageLine) {
        if (imageLine.bitmap != null) {
            printer?.addTextAlign(imageLine.alignStyle.epsonAlign)
            val imageWidth = imageLine.bitmap?.width ?: imageLine.width
            val imageHeight = imageLine.bitmap?.height ?: imageLine.height
            printer?.addImage(
                imageLine.bitmap,
                imageLine.horizontalStartPosition,
                imageLine.verticalStartPosition,
                imageWidth,
                imageHeight,
                imageLine.color.colorInt,
                imageLine.printerColorMode.colorMode,
                imageLine.printerHalftone.halftoneMode,
                imageLine.brightness,
                imageLine.compress.compressMode
            )
        }
    }

    @Throws(Exception::class)
    private fun openCashDrawer(){
        printer?.addPulse(Printer.PARAM_DEFAULT, Printer.PARAM_DEFAULT)
    }
    @Throws(Exception::class)
    private fun writeFeedCutLine() {
        printer?.addCut(Printer.CUT_FEED)
    }

    @Throws(Exception::class)
    private fun writeFeedLine(feedLine: FeedLine) {
        printer?.addFeedLine(feedLine.number)
    }


    @Throws(Exception::class)
    private fun writeStringLine(stringLine: StringLine) {
        val styleLine = stringLine.styleLine
        val leftExtraSpace =
            if (styleLine.alignStyle == AlignStyle.CENTER) 0 else styleLine.extraLeftSpace
        if (styleLine.isForQr) {
            printer?.addTextAlign(AlignStyle.CENTER.epsonAlign)
            printer?.addSymbol(
                stringLine.text,
                Printer.SYMBOL_QRCODE_MODEL_2,
                Printer.LEVEL_M,
                5,
                5,
                0
            )
        } else {
            printer?.addTextAlign(styleLine.alignStyle.epsonAlign)

            styleLine.fontStyle?.let {
                printer?.addTextFont(it.fontStyle)
            }
            when (styleLine.fontSize) {
                FontSize.FONT_SIZE_SMALL -> printer?.addTextSize(1, 1)
                FontSize.FONT_SIZE_MEDIUM -> printer?.addTextSize(2, 1)
                FontSize.FONT_SIZE_LARGE -> printer?.addTextSize(2, 2)
                FontSize.FONT_SIZE_MODERATE -> printer?.addTextSize(1, 2)
            }

            printer?.addTextStyle(
                checkTextStyle(styleLine.textStyle.reverse),
                checkTextStyle(styleLine.textStyle.underscore),
                checkTextStyle(styleLine.textStyle.bold),
                styleLine.textStyle.color
            )

            val font = styleLine.fontStyle?.fontStyle ?: Printer.FONT_A
            val paperSize = styleLine.paperSize
            val textWidth =
                if (styleLine.fontSize == FontSize.FONT_SIZE_SMALL || styleLine.fontSize == FontSize.FONT_SIZE_MODERATE) 1 else 2

            val maxChars = getMaxCharsPerLine(paperSize, font, textWidth)
            if (stringLine.text.toString().contains("-")) {
                logData("${" ".repeat(leftExtraSpace)}${stringLine.text}", styleLine.alignStyle)
                printer?.addText("${" ".repeat(leftExtraSpace)}${stringLine.text}\n")
            } else {
                val wrappedText = if (!stringLine.text.isNullOrEmpty()) wrapText(
                    stringLine.text.toString(),
                    maxChars,
                    leftExtraSpace
                ) else ""
                if (styleLine.isForSameLine) {
                    logData("$wrappedText", styleLine.alignStyle)
                    printer?.addText(wrappedText)
                } else {
                    logData("$wrappedText", styleLine.alignStyle)
                    printer?.addText("$wrappedText\n")
                }
            }
        }
    }

    private fun getMaxCharsPerLine(paperSize: PaperSize, font: Int, textWidth: Int): Int {
        val charLength = when (paperSize) {
            PaperSize.PAPER_SIZE_SMALL -> PaperSize.PAPER_SIZE_SMALL.paperSize
            PaperSize.PAPER_SIZE_MEDIUM -> PaperSize.PAPER_SIZE_MEDIUM.paperSize
            PaperSize.PAPER_SIZE_LARGE -> PaperSize.PAPER_SIZE_LARGE.paperSize
        }

        val baseChars = when (font) {
            Printer.FONT_B -> charLength // FONT_B is narrower
            else -> charLength
        }
        return (baseChars / textWidth).coerceAtLeast(1)
    }

    private fun wrapText(text: String, maxCharsPerLine: Int, indentSpaces: Int = 0): String {
        val indent = " ".repeat(indentSpaces)
        val effectiveWidth = maxCharsPerLine - indentSpaces
        val result = StringBuilder()

        // Preserve leading spaces
        val leadingSpaces = text.takeWhile { it == ' ' }
        val content = text.drop(leadingSpaces.length)

        val words = Regex("\\S+\\s*").findAll(content).map { it.value }.toList()

        var line = StringBuilder(leadingSpaces)

        for (word in words) {
            if (line.length + word.length > effectiveWidth) {
                result.append(indent).append(line.toString().trimEnd()).append("\n")
                line = StringBuilder()
            }
            line.append(word)
        }

        if (line.isNotEmpty()) {
            result.append(indent).append(line.toString().trimEnd())
        }

        return result.toString()
    }

    @Throws(Exception::class)
    private fun writeStringLine(stringLine: StringLineKeyValue) {
        applyStyleAndText(
            "${" ".repeat(stringLine.styleLine1.extraLeftSpace)}${stringLine.text1}",
            stringLine.styleLine1
        )
        applyStyleAndText("${stringLine.text2}\n", stringLine.styleLine2)
    }

    private fun applyStyleAndText(text: String, style: StyleLine) {
        printer?.apply {
            addTextAlign(style.alignStyle.epsonAlign)
            style.fontStyle?.let { addTextFont(it.fontStyle) }
            when (style.fontSize) {
                FontSize.FONT_SIZE_SMALL -> addTextSize(1, 1)
                FontSize.FONT_SIZE_MEDIUM -> addTextSize(2, 1)
                FontSize.FONT_SIZE_LARGE -> addTextSize(2, 2)
                FontSize.FONT_SIZE_MODERATE -> addTextSize(1, 2)
            }
//            addTextSize(style.textWidth, style.textHeight)
            addTextStyle(
                checkTextStyle(style.textStyle.reverse),
                checkTextStyle(style.textStyle.underscore),
                checkTextStyle(style.textStyle.bold),
                style.textStyle.color
            )
            logData("$text", style.alignStyle)
            addText(text)
        }
    }


    /**
     * checkTextStyleBoolean method return correct value of Printer Parameter
     * If it is not null it will send the correct parameter matching to boolean
     * true -->  Printer.TRUE
     * false --> Printer.FALSE
     * if it is null it will send back default value Printer.PARAM_DEFAULT
     *
     * @param isEnable
     * @return Int : corresponding to printer parameter
     */
    private fun checkTextStyle(isEnable: Boolean?): Int {
        return isEnable?.let { if (isEnable) Printer.TRUE else Printer.FALSE }
            ?: Printer.PARAM_DEFAULT
    }
}
