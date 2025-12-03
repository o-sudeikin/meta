package com.telxira.smsportal.pricing.core.service.pdfgeneration;

import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.*;
import java.util.List;
import java.io.IOException;

public class PdfDrawingUtils {

    private final PDPageContentStream stream;
    private final PDType0Font font;

    public PdfDrawingUtils(PDPageContentStream stream, PDType0Font font) {
        this.stream = stream;
        this.font = font;
    }

    public void drawText(String text, float x, float y, int fontSize, Color color) throws IOException {
        stream.beginText();
        stream.setFont(font, fontSize);
        stream.setNonStrokingColor(color);
        stream.newLineAtOffset(x, y);
        stream.showText(text);
        stream.endText();
    }

    public void drawLine(float startX, float startY, float endX, float endY, float width, Color color) throws IOException {
        stream.setStrokingColor(color);
        stream.setLineWidth(width);
        stream.moveTo(startX, startY);
        stream.lineTo(endX, endY);
        stream.stroke();
    }

    public float textWidth(String text, int fontSize) throws IOException {
        return font.getStringWidth(text) / 1000 * fontSize;
    }

    public void drawTextBlock(List<String> lines, float x, float y, int fontSize, Color color, float leading) throws IOException {
        stream.beginText();
        stream.setFont(font, fontSize);
        stream.setNonStrokingColor(color);
        stream.newLineAtOffset(x, y);
        stream.setLeading(leading);
        for (String line : lines) {
            stream.showText(line);
            stream.newLine();
        }
        stream.endText();
    }

}
