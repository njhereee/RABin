package com.rabin.rabinapp.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;
import android.util.Log;
import com.rabin.rabinapp.model.WorkDetail;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * PDF Generator untuk Work Detail (HouseTypeDetailFragment)
 * Digunakan untuk generate PDF dari WorkDetail (tipe rumah) dengan semua kategori, items, material, dan upah
 */
public class WorkDetailPDFGenerator {
    private static final String TAG = "WorkDetailPDFGenerator";
    private static final float PAGE_WIDTH = 595; // A4 width in points
    private static final float PAGE_HEIGHT = 842; // A4 height in points
    private static final float MARGIN = 50;
    private static final float LINE_HEIGHT = 18;
    private static final float TITLE_SIZE = 20;
    private static final float HEADER_SIZE = 14;
    private static final float NORMAL_SIZE = 10;
    private static final float SMALL_SIZE = 8;
    
    // Column positions for table
    private static final float COL1 = MARGIN; // Item name
    private static final float COL2 = COL1 + 200; // Volume
    private static final float COL3 = COL2 + 80; // Material
    private static final float COL4 = COL3 + 80; // Upah
    private static final float COL5 = COL4 + 100; // Total

    public static String generatePDF(Context context, WorkDetail workDetail) {
        try {
            if (workDetail == null) {
                Log.e(TAG, "WorkDetail is null");
                return null;
            }
            
            if (workDetail.getPekerjaan() == null || workDetail.getPekerjaan().isEmpty()) {
                Log.e(TAG, "WorkDetail has no pekerjaan data");
                return null;
            }
            
            Log.d(TAG, "Starting PDF generation for type: " + workDetail.getTipe());
            
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        Paint titlePaint = new Paint();
        Paint headerPaint = new Paint();

        // Setup paints
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(TITLE_SIZE);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextAlign(Paint.Align.LEFT);

        headerPaint.setColor(Color.BLACK);
        headerPaint.setTextSize(HEADER_SIZE);
        headerPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        headerPaint.setTextAlign(Paint.Align.LEFT);

        paint.setColor(Color.BLACK);
        paint.setTextSize(NORMAL_SIZE);
        paint.setTextAlign(Paint.Align.LEFT);

        // Create header background paint (reusable)
        Paint headerBgPaint = new Paint();
        headerBgPaint.setColor(Color.LTGRAY);

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder((int) PAGE_WIDTH, (int) PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        float yPos = MARGIN;
        float xPos = MARGIN;

        // Title (centered)
        String title = "LAPORAN DETAIL RAB TIPE " + workDetail.getTipe();
        float titleWidth = titlePaint.measureText(title);
        canvas.drawText(title, (PAGE_WIDTH - titleWidth) / 2, yPos, titlePaint);
        yPos += LINE_HEIGHT * 2;

        // Basic Info
        paint.setTextSize(NORMAL_SIZE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("Deskripsi: " + workDetail.getDeskripsi(), xPos, yPos, paint);
        yPos += LINE_HEIGHT;
        canvas.drawText("Luas Bangunan: " + workDetail.getLuasBangunan() + " " + workDetail.getSatuanLuas(), xPos, yPos, paint);
        yPos += LINE_HEIGHT;
        canvas.drawText("Kamar Tidur: " + workDetail.getKamarTidur() + " | Kamar Mandi: " + workDetail.getKamarMandi(), xPos, yPos, paint);
        yPos += LINE_HEIGHT;
        canvas.drawText("Lokasi: " + workDetail.getLokasi() + " | Tahun: " + workDetail.getTahun(), xPos, yPos, paint);
        yPos += LINE_HEIGHT * 2;

        // Draw line
        Paint linePaint = new Paint();
        linePaint.setColor(Color.BLACK);
        linePaint.setStrokeWidth(1);
        canvas.drawLine(xPos, yPos, PAGE_WIDTH - MARGIN, yPos, linePaint);
        yPos += LINE_HEIGHT * 1.5f;

        // Work Categories
        for (WorkDetail.WorkCategory category : workDetail.getPekerjaan()) {
            // Check if we need a new page
            if (yPos > PAGE_HEIGHT - 250) {
                pdfDocument.finishPage(page);
                pageInfo = new PdfDocument.PageInfo.Builder((int) PAGE_WIDTH, (int) PAGE_HEIGHT, pdfDocument.getPages().size() + 1).create();
                page = pdfDocument.startPage(pageInfo);
                canvas = page.getCanvas();
                yPos = MARGIN;
            }

            // Category Header
            headerPaint.setTextSize(HEADER_SIZE);
            headerPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            canvas.drawText(category.getKategori(), xPos, yPos, headerPaint);
            yPos += LINE_HEIGHT * 1.5f;

            // Table Header for Items
            paint.setTextSize(NORMAL_SIZE);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            float headerY = yPos;
            
            // Draw header background
            canvas.drawRect(COL1 - 5, headerY - LINE_HEIGHT * 0.8f, COL5 + 85, headerY + LINE_HEIGHT * 0.5f, headerBgPaint);
            
            canvas.drawText("Nama Pekerjaan", COL1, headerY, paint);
            canvas.drawText("Volume", COL2, headerY, paint);
            canvas.drawText("Material", COL3, headerY, paint);
            canvas.drawText("Upah", COL4, headerY, paint);
            canvas.drawText("Total", COL5, headerY, paint);
            yPos += LINE_HEIGHT * 1.3f;
            
            // Draw header line
            canvas.drawLine(COL1, yPos, COL5 + 80, yPos, linePaint);
            yPos += LINE_HEIGHT * 0.5f;

            // Work Items
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            paint.setTextSize(NORMAL_SIZE);
            
            for (WorkDetail.WorkItem item : category.getItems()) {
                // Check if we need a new page
                if (yPos > PAGE_HEIGHT - 200) {
                    pdfDocument.finishPage(page);
                    pageInfo = new PdfDocument.PageInfo.Builder((int) PAGE_WIDTH, (int) PAGE_HEIGHT, pdfDocument.getPages().size() + 1).create();
                    page = pdfDocument.startPage(pageInfo);
                    canvas = page.getCanvas();
                    yPos = MARGIN;
                    
                    // Redraw header
                    paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                    headerY = yPos;
                    
                    // Draw header background (reuse headerBgPaint)
                    headerBgPaint.setColor(Color.LTGRAY);
                    canvas.drawRect(COL1 - 5, headerY - LINE_HEIGHT * 0.8f, COL5 + 85, headerY + LINE_HEIGHT * 0.5f, headerBgPaint);
                    
                    canvas.drawText("Nama Pekerjaan", COL1, headerY, paint);
                    canvas.drawText("Volume", COL2, headerY, paint);
                    canvas.drawText("Material", COL3, headerY, paint);
                    canvas.drawText("Upah", COL4, headerY, paint);
                    canvas.drawText("Total", COL5, headerY, paint);
                    yPos += LINE_HEIGHT * 1.3f;
                    canvas.drawLine(COL1, yPos, COL5 + 80, yPos, linePaint);
                    yPos += LINE_HEIGHT * 0.5f;
                    paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
                }

                // Item name (wrap if too long)
                String itemName = item.getNama();
                float itemNameWidth = COL2 - COL1 - 10;
                float currentY = yPos;
                
                if (paint.measureText(itemName) > itemNameWidth) {
                    // Wrap text
                    String[] words = itemName.split(" ");
                    StringBuilder line = new StringBuilder();
                    for (String word : words) {
                        String testLine = line.length() > 0 ? line.toString() + " " + word : word;
                        if (paint.measureText(testLine) > itemNameWidth && line.length() > 0) {
                            canvas.drawText(line.toString(), COL1, currentY, paint);
                            currentY += LINE_HEIGHT * 0.9f;
                            line = new StringBuilder(word);
                        } else {
                            line = new StringBuilder(testLine);
                        }
                    }
                    if (line.length() > 0) {
                        canvas.drawText(line.toString(), COL1, currentY, paint);
                    }
                    yPos = currentY;
                } else {
                    canvas.drawText(itemName, COL1, yPos, paint);
                }
                
                // Volume
                String volume = String.format(Locale.getDefault(), "%.2f %s", item.getVolume(), item.getSatuan());
                float volumeY = yPos;
                if (paint.measureText(volume) > COL3 - COL2 - 5) {
                    // Split volume if too long
                    String volNum = String.format(Locale.getDefault(), "%.2f", item.getVolume());
                    canvas.drawText(volNum, COL2, volumeY, paint);
                    volumeY += LINE_HEIGHT * 0.8f;
                    canvas.drawText(item.getSatuan(), COL2, volumeY, paint);
                } else {
                    canvas.drawText(volume, COL2, volumeY, paint);
                }
                
                // Material total (right aligned)
                String materialTotal = CurrencyFormatter.formatWithoutSymbol(item.getTotalMaterial());
                float materialX = COL3 + (COL4 - COL3 - paint.measureText(materialTotal)) / 2;
                canvas.drawText(materialTotal, materialX, yPos, paint);
                
                // Upah total (right aligned)
                String upahTotal = CurrencyFormatter.formatWithoutSymbol(item.getTotalUpah());
                float upahX = COL4 + (COL5 - COL4 - paint.measureText(upahTotal)) / 2;
                canvas.drawText(upahTotal, upahX, yPos, paint);
                
                // Total (right aligned, bold)
                paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                String total = CurrencyFormatter.formatWithoutSymbol(item.getTotal());
                float totalX = COL5 + (COL5 + 80 - COL5 - paint.measureText(total)) / 2;
                canvas.drawText(total, totalX, yPos, paint);
                paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
                
                yPos = Math.max(yPos, volumeY) + LINE_HEIGHT * 1.2f;
                
                // Draw detail materials and labors below (if space available and not too many items)
                if (yPos < PAGE_HEIGHT - 120 && 
                    ((item.getMaterial() != null && item.getMaterial().size() <= 3) || item.getMaterial() == null) &&
                    ((item.getUpah() != null && item.getUpah().size() <= 3) || item.getUpah() == null)) {
                    paint.setTextSize(SMALL_SIZE);
                    float detailX = COL1 + 15;
                    float maxWidth = PAGE_WIDTH - detailX - MARGIN;
                    
                    // Materials detail
                    if (item.getMaterial() != null && !item.getMaterial().isEmpty()) {
                        for (WorkDetail.MaterialDetail material : item.getMaterial()) {
                            if (yPos > PAGE_HEIGHT - 100) break;
                            
                            String jenis = material.getJenis();
                            String materialVolume = String.format(Locale.getDefault(), "%.2f", material.getVolume()) + " " + material.getSatuan();
                            String harga = CurrencyFormatter.formatWithoutSymbol(material.getHargaSatuan());
                            String jumlah = CurrencyFormatter.formatWithoutSymbol(material.getJumlah());
                            
                            // Format: • Jenis: Volume x Harga = Jumlah
                            String materialText = "• " + jenis + ": " + materialVolume + " x " + harga + " = " + jumlah;
                            
                            // Wrap text if too long
                            if (paint.measureText(materialText) > maxWidth) {
                                // First line: • Jenis: Volume
                                String firstLine = "• " + jenis + ": " + materialVolume;
                                if (paint.measureText(firstLine) > maxWidth) {
                                    // Truncate jenis if needed
                                    String truncatedJenis = jenis;
                                    while (paint.measureText("• " + truncatedJenis + ": " + materialVolume) > maxWidth && truncatedJenis.length() > 0) {
                                        truncatedJenis = truncatedJenis.substring(0, truncatedJenis.length() - 1);
                                    }
                                    firstLine = "• " + truncatedJenis + (truncatedJenis.length() < jenis.length() ? "..." : "") + ": " + materialVolume;
                                }
                                canvas.drawText(firstLine, detailX, yPos, paint);
                                yPos += LINE_HEIGHT * 0.8f;
                                
                                // Second line: x Harga = Jumlah
                                String secondLine = "  x " + harga + " = " + jumlah;
                                canvas.drawText(secondLine, detailX, yPos, paint);
                                yPos += LINE_HEIGHT * 0.8f;
                            } else {
                                canvas.drawText(materialText, detailX, yPos, paint);
                                yPos += LINE_HEIGHT * 0.8f;
                            }
                        }
                    }
                    
                    // Labors detail
                    if (item.getUpah() != null && !item.getUpah().isEmpty()) {
                        for (WorkDetail.LaborDetail labor : item.getUpah()) {
                            if (yPos > PAGE_HEIGHT - 100) break;
                            
                            String jenis = labor.getJenis();
                            String laborVolume = String.format(Locale.getDefault(), "%.2f", labor.getVolume()) + " " + labor.getSatuan();
                            String harga = CurrencyFormatter.formatWithoutSymbol(labor.getHargaSatuan());
                            String jumlah = CurrencyFormatter.formatWithoutSymbol(labor.getJumlah());
                            
                            // Format: • Jenis: Volume x Harga = Jumlah
                            String laborText = "• " + jenis + ": " + laborVolume + " x " + harga + " = " + jumlah;
                            
                            // Wrap text if too long
                            if (paint.measureText(laborText) > maxWidth) {
                                // First line: • Jenis: Volume
                                String firstLine = "• " + jenis + ": " + laborVolume;
                                if (paint.measureText(firstLine) > maxWidth) {
                                    // Truncate jenis if needed
                                    String truncatedJenis = jenis;
                                    while (paint.measureText("• " + truncatedJenis + ": " + laborVolume) > maxWidth && truncatedJenis.length() > 0) {
                                        truncatedJenis = truncatedJenis.substring(0, truncatedJenis.length() - 1);
                                    }
                                    firstLine = "• " + truncatedJenis + (truncatedJenis.length() < jenis.length() ? "..." : "") + ": " + laborVolume;
                                }
                                canvas.drawText(firstLine, detailX, yPos, paint);
                                yPos += LINE_HEIGHT * 0.8f;
                                
                                // Second line: x Harga = Jumlah
                                String secondLine = "  x " + harga + " = " + jumlah;
                                canvas.drawText(secondLine, detailX, yPos, paint);
                                yPos += LINE_HEIGHT * 0.8f;
                            } else {
                                canvas.drawText(laborText, detailX, yPos, paint);
                                yPos += LINE_HEIGHT * 0.8f;
                            }
                        }
                    }
                    
                    paint.setTextSize(NORMAL_SIZE);
                    yPos += LINE_HEIGHT * 0.3f;
                }
            }

            // Category subtotals
            yPos += LINE_HEIGHT * 0.5f;
            canvas.drawLine(COL1, yPos, COL5 + 80, yPos, linePaint);
            yPos += LINE_HEIGHT;
            
            paint.setTextSize(NORMAL_SIZE);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            String subtotalLabel = "Subtotal " + category.getKategori();
            // Truncate if too long
            if (paint.measureText(subtotalLabel) > COL2 - COL1 - 10) {
                while (paint.measureText(subtotalLabel + "...") > COL2 - COL1 - 10 && subtotalLabel.length() > 0) {
                    subtotalLabel = subtotalLabel.substring(0, subtotalLabel.length() - 1);
                }
                subtotalLabel = subtotalLabel + "...";
            }
            canvas.drawText(subtotalLabel, COL1, yPos, paint);
            
            // Right align numbers
            String subtotalMaterial = CurrencyFormatter.formatWithoutSymbol(category.getSubtotalMaterial());
            float subtotalMaterialX = COL3 + (COL4 - COL3 - paint.measureText(subtotalMaterial)) / 2;
            canvas.drawText(subtotalMaterial, subtotalMaterialX, yPos, paint);
            
            String subtotalUpah = CurrencyFormatter.formatWithoutSymbol(category.getSubtotalUpah());
            float subtotalUpahX = COL4 + (COL5 - COL4 - paint.measureText(subtotalUpah)) / 2;
            canvas.drawText(subtotalUpah, subtotalUpahX, yPos, paint);
            
            String subtotal = CurrencyFormatter.formatWithoutSymbol(category.getSubtotal());
            float subtotalX = COL5 + (COL5 + 80 - COL5 - paint.measureText(subtotal)) / 2;
            canvas.drawText(subtotal, subtotalX, yPos, paint);
            yPos += LINE_HEIGHT * 2;
            
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        }

        // Grand Total & Ringkasan Biaya Lengkap
        if (yPos > PAGE_HEIGHT - 200) {
            pdfDocument.finishPage(page);
            pageInfo = new PdfDocument.PageInfo.Builder((int) PAGE_WIDTH, (int) PAGE_HEIGHT, pdfDocument.getPages().size() + 1).create();
            page = pdfDocument.startPage(pageInfo);
            canvas = page.getCanvas();
            yPos = MARGIN;
        }

        yPos += LINE_HEIGHT;
        canvas.drawLine(COL1, yPos, COL5 + 80, yPos, linePaint);
        yPos += LINE_HEIGHT * 1.5f;

        paint.setTextSize(HEADER_SIZE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        String summaryTitle = "RINGKASAN BIAYA";
        float summaryWidth = paint.measureText(summaryTitle);
        canvas.drawText(summaryTitle, (PAGE_WIDTH - summaryWidth) / 2, yPos, paint);
        yPos += LINE_HEIGHT * 2;

        paint.setTextSize(NORMAL_SIZE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextAlign(Paint.Align.LEFT);
        
        // Total Material
        canvas.drawText("Total Material:", COL1, yPos, paint);
        String totalMaterial = CurrencyFormatter.formatWithoutSymbol(workDetail.getTotalMaterial());
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(totalMaterial, COL5 + 80, yPos, paint);
        yPos += LINE_HEIGHT * 1.2f;
        paint.setTextAlign(Paint.Align.LEFT);
        
        // Total Upah
        canvas.drawText("Total Upah:", COL1, yPos, paint);
        String totalUpah = CurrencyFormatter.formatWithoutSymbol(workDetail.getTotalUpah());
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(totalUpah, COL5 + 80, yPos, paint);
        yPos += LINE_HEIGHT * 1.2f;
        paint.setTextAlign(Paint.Align.LEFT);
        
        // Subtotal Material + Upah
        canvas.drawText("Subtotal Material + Upah:", COL1, yPos, paint);
        String subtotalMaterialUpah = CurrencyFormatter.formatWithoutSymbol(workDetail.getSubtotalMaterialUpah());
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(subtotalMaterialUpah, COL5 + 80, yPos, paint);
        yPos += LINE_HEIGHT * 1.5f;
        paint.setTextAlign(Paint.Align.LEFT);
        
        canvas.drawLine(COL1, yPos, COL5 + 80, yPos, linePaint);
        yPos += LINE_HEIGHT * 1.2f;
        
        // Overhead & Profit
        canvas.drawText("Overhead & Profit (10%):", COL1, yPos, paint);
        String overheadProfit = CurrencyFormatter.formatWithoutSymbol(workDetail.getOverheadProfit());
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(overheadProfit, COL5 + 80, yPos, paint);
        yPos += LINE_HEIGHT * 1.2f;
        paint.setTextAlign(Paint.Align.LEFT);
        
        // PPN
        canvas.drawText("PPN (11%):", COL1, yPos, paint);
        String ppn = CurrencyFormatter.formatWithoutSymbol(workDetail.getPpn());
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(ppn, COL5 + 80, yPos, paint);
        yPos += LINE_HEIGHT * 2;
        paint.setTextAlign(Paint.Align.LEFT);

        canvas.drawLine(COL1, yPos, COL5 + 80, yPos, linePaint);
        yPos += LINE_HEIGHT * 1.5f;

        // Grand Total
        paint.setTextSize(HEADER_SIZE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        String grandTotalText = "GRAND TOTAL: " + CurrencyFormatter.formatWithoutSymbol(workDetail.getGrandTotal());
        float grandTotalWidth = paint.measureText(grandTotalText);
        canvas.drawText(grandTotalText, (PAGE_WIDTH - grandTotalWidth) / 2, yPos, paint);
        yPos += LINE_HEIGHT * 2;
        
        // Biaya per m²
        paint.setTextSize(NORMAL_SIZE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("Biaya per m²:", COL1, yPos, paint);
        String biayaPerMeter = CurrencyFormatter.formatWithoutSymbol(workDetail.getBiayaPerMeter());
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(biayaPerMeter, COL5 + 80, yPos, paint);
        yPos += LINE_HEIGHT * 1.5f;
        paint.setTextAlign(Paint.Align.LEFT);
        
        // Persentase
        canvas.drawText("Persentase Material: " + workDetail.getPersentaseMaterial() + "%", COL1, yPos, paint);
        yPos += LINE_HEIGHT * 1.2f;
        canvas.drawText("Persentase Upah: " + workDetail.getPersentaseUpah() + "%", COL1, yPos, paint);

        // Footer
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        yPos = PAGE_HEIGHT - MARGIN;
        paint.setTextSize(SMALL_SIZE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setColor(Color.GRAY);
        canvas.drawText("Dibuat pada: " + sdf.format(new Date()), xPos, yPos, paint);

        pdfDocument.finishPage(page);

        // Save file
        File outputDir;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            File baseDir = context.getExternalFilesDir(null);
            if (baseDir == null) {
                Log.e(TAG, "External files dir is null");
                pdfDocument.close();
                return null;
            }
            outputDir = new File(baseDir, "Download");
        } else {
            outputDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        }

        if (outputDir == null) {
            Log.e(TAG, "Output directory is null");
            pdfDocument.close();
            return null;
        }

        if (!outputDir.exists()) {
            boolean created = outputDir.mkdirs();
            if (!created) {
                Log.e(TAG, "Failed to create directory: " + outputDir.getAbsolutePath());
                pdfDocument.close();
                return null;
            }
        }

        String fileName = "RAB_Detail_Tipe_" + workDetail.getTipe() + "_" + System.currentTimeMillis() + ".pdf";
        File file = new File(outputDir, fileName);

            try {
                FileOutputStream fos = new FileOutputStream(file);
                pdfDocument.writeTo(fos);
                pdfDocument.close();
                fos.close();
                Log.d(TAG, "PDF saved successfully to: " + file.getAbsolutePath());
                return file.getAbsolutePath();
            } catch (IOException e) {
                Log.e(TAG, "Error saving PDF file: " + e.getMessage(), e);
                e.printStackTrace();
                if (pdfDocument != null) {
                    pdfDocument.close();
                }
                return null;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error generating PDF: " + e.getMessage(), e);
            e.printStackTrace();
            return null;
        }
    }
}

