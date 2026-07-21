package com.rabin.rabinapp.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;
import com.rabin.rabinapp.model.SummaryItem;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * PDF Generator untuk Input Manual (SummaryFragment)
 * Digunakan untuk generate PDF dari SummaryItem list
 */
public class ManualInputPDFGenerator {
    private static final int PAGE_WIDTH = 595; // A4 width in points (8.27 inches)
    private static final int PAGE_HEIGHT = 842; // A4 height in points (11.69 inches)
    private static final int MARGIN = 50;
    private static final int LOGO_SIZE = 80;

    public static String generatePDF(Context context, String projectName, List<SummaryItem> items, double total) {
        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        int yPos = MARGIN;

        // Draw logo
        try {
            Bitmap logo = BitmapFactory.decodeResource(context.getResources(), 
                    context.getResources().getIdentifier("logorabin", "drawable", context.getPackageName()));
            if (logo != null) {
                Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, LOGO_SIZE, LOGO_SIZE, true);
                canvas.drawBitmap(scaledLogo, MARGIN, yPos, paint);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        yPos += LOGO_SIZE + 30;

        // Title
        paint.setTextSize(24);
        paint.setFakeBoldText(true);
        canvas.drawText("RAB Summary", MARGIN, yPos, paint);
        yPos += 40;

        // Project name
        paint.setTextSize(18);
        paint.setFakeBoldText(false);
        canvas.drawText("Project: " + projectName, MARGIN, yPos, paint);
        yPos += 30;

        // Date
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        canvas.drawText("Date: " + sdf.format(new Date()), MARGIN, yPos, paint);
        yPos += 40;

        // Table header
        paint.setTextSize(12);
        paint.setFakeBoldText(true);
        int col1 = MARGIN;
        int col2 = col1 + 200;
        int col3 = col2 + 80;
        int col4 = col3 + 80;
        int col5 = col4 + 100;

        canvas.drawText("Item", col1, yPos, paint);
        canvas.drawText("Unit", col2, yPos, paint);
        canvas.drawText("Qty", col3, yPos, paint);
        canvas.drawText("Price", col4, yPos, paint);
        canvas.drawText("Subtotal", col5, yPos, paint);
        yPos += 30;

        // Draw line
        canvas.drawLine(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos, paint);
        yPos += 20;

        // Table rows
        paint.setFakeBoldText(false);
        paint.setTextSize(10);
        for (SummaryItem item : items) {
            if (yPos > PAGE_HEIGHT - 100) {
                pdfDocument.finishPage(page);
                pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pdfDocument.getPages().size() + 1).create();
                page = pdfDocument.startPage(pageInfo);
                canvas = page.getCanvas();
                yPos = MARGIN + 30;
            }

            String itemName = item.getName();
            if (itemName.length() > 25) {
                itemName = itemName.substring(0, 22) + "...";
            }
            canvas.drawText(itemName, col1, yPos, paint);
            canvas.drawText(item.getUnit(), col2, yPos, paint);
            canvas.drawText(String.valueOf(item.getQuantity()), col3, yPos, paint);
            canvas.drawText(CurrencyFormatter.formatWithoutSymbol(item.getUnitPrice()), col4, yPos, paint);
            canvas.drawText(CurrencyFormatter.formatWithoutSymbol(item.getSubtotal()), col5, yPos, paint);
            yPos += 25;
        }

        yPos += 20;
        canvas.drawLine(MARGIN, yPos, PAGE_WIDTH - MARGIN, yPos, paint);
        yPos += 30;

        // Total
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText("TOTAL: " + CurrencyFormatter.format(total), col5 - 100, yPos, paint);

        pdfDocument.finishPage(page);

        // Save file
        File outputDir;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            // Use app-specific directory (no permission needed)
            outputDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        } else {
            // Use public Downloads directory
            outputDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        }
        if (outputDir != null && !outputDir.exists()) {
            outputDir.mkdirs();
        }
        String fileName = "RAB_" + System.currentTimeMillis() + ".pdf";
        File file = new File(outputDir, fileName);

        try {
            pdfDocument.writeTo(new FileOutputStream(file));
            pdfDocument.close();
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            pdfDocument.close();
            return null;
        }
    }
}

