package com.rabin.rabinapp.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import com.rabin.rabinapp.model.SummaryItem;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExcelGenerator {
    private static final String TAG = "ExcelGenerator";

    public static String generateExcel(Context context, String projectName, List<SummaryItem> items, double total) {
        XSSFWorkbook workbook = null;
        FileOutputStream fos = null;

        try {
            Log.d(TAG, "=== STARTING EXCEL GENERATION ===");
            Log.d(TAG, "Project: " + projectName);
            Log.d(TAG, "Items count: " + (items != null ? items.size() : 0));
            Log.d(TAG, "Total: " + total);

            if (items == null || items.isEmpty()) {
                Log.e(TAG, "ERROR: Items list is null or empty");
                return null;
            }

            // Step 1: Create workbook
            Log.d(TAG, "Step 1: Creating workbook...");
            try {
                workbook = new XSSFWorkbook();
                Log.d(TAG, "✓ Workbook created successfully");
            } catch (Exception e) {
                Log.e(TAG, "✗ Failed to create workbook: " + e.getMessage(), e);
                return null;
            }

            // Step 2: Create sheet
            Log.d(TAG, "Step 2: Creating sheet...");
            Sheet sheet;
            try {
                sheet = workbook.createSheet("Ringkasan RAB");
                Log.d(TAG, "✓ Sheet created successfully");
            } catch (Exception e) {
                Log.e(TAG, "✗ Failed to create sheet: " + e.getMessage(), e);
                workbook.close();
                return null;
            }

            // Step 3: Create styles
            Log.d(TAG, "Step 3: Creating styles...");
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            Log.d(TAG, "✓ Styles created successfully");

            // Step 4: Add data
            Log.d(TAG, "Step 4: Adding data to sheet...");
            int rowNum = 0;

            // Title
            Row titleRow = sheet.createRow(rowNum++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Ringkasan RAB");
            titleCell.setCellStyle(titleStyle);
            rowNum++;

            // Project name
            Row projectRow = sheet.createRow(rowNum++);
            projectRow.createCell(0).setCellValue("Proyek: " + projectName);
            rowNum++;

            // Date
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
            Row dateRow = sheet.createRow(rowNum++);
            dateRow.createCell(0).setCellValue("Tanggal: " + sdf.format(new Date()));
            rowNum++;

            // Header row
            Row headerRow = sheet.createRow(rowNum++);
            String[] headers = {"Item", "Unit", "Jumlah", "Harga", "Subtotal"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int dataCount = 0;
            for (SummaryItem item : items) {
                if (item == null) {
                    Log.w(TAG, "Skipping null item");
                    continue;
                }
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(item.getName() != null ? item.getName() : "");
                row.createCell(1).setCellValue(item.getUnit() != null ? item.getUnit() : "");
                row.createCell(2).setCellValue(item.getQuantity());
                row.createCell(3).setCellValue(item.getUnitPrice());
                row.createCell(4).setCellValue(item.getSubtotal());
                dataCount++;
            }
            Log.d(TAG, "✓ Added " + dataCount + " data rows");

            // Total row
            rowNum++;
            Row totalRow = sheet.createRow(rowNum);
            Cell totalLabelCell = totalRow.createCell(3);
            totalLabelCell.setCellValue("TOTAL:");
            totalLabelCell.setCellStyle(headerStyle);
            Cell totalValueCell = totalRow.createCell(4);
            totalValueCell.setCellValue(total);
            totalValueCell.setCellStyle(headerStyle);

            // Set column widths manually (autoSizeColumn requires AWT which is not available on Android)
            Log.d(TAG, "Step 5: Setting column widths...");
            try {
                // Set reasonable column widths (in units of 1/256th of a character width)
                sheet.setColumnWidth(0, 15000); // Item - 15 characters
                sheet.setColumnWidth(1, 4000);  // Unit - 4 characters
                sheet.setColumnWidth(2, 5000);  // Jumlah - 5 characters
                sheet.setColumnWidth(3, 8000);  // Harga - 8 characters
                sheet.setColumnWidth(4, 10000); // Subtotal - 10 characters
                Log.d(TAG, "✓ Column widths set");
            } catch (Exception e) {
                Log.w(TAG, "⚠ Failed to set column widths: " + e.getMessage());
                // Continue anyway - columns will use default width
            }

            // Step 6: Prepare output directory
            Log.d(TAG, "Step 6: Preparing output directory...");
            File outputDir;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                File baseDir = context.getExternalFilesDir(null);
                if (baseDir == null) {
                    Log.e(TAG, "✗ External files dir is null");
                    workbook.close();
                    return null;
                }
                outputDir = new File(baseDir, "Download");
                Log.d(TAG, "Using app-specific dir: " + outputDir.getAbsolutePath());
            } else {
                outputDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                Log.d(TAG, "Using public Downloads: " + (outputDir != null ? outputDir.getAbsolutePath() : "null"));
            }

            if (outputDir == null) {
                Log.e(TAG, "✗ Output directory is null");
                workbook.close();
                return null;
            }

            if (!outputDir.exists()) {
                Log.d(TAG, "Creating directory: " + outputDir.getAbsolutePath());
                boolean created = outputDir.mkdirs();
                if (!created) {
                    Log.e(TAG, "✗ Failed to create directory");
                    workbook.close();
                    return null;
                }
                Log.d(TAG, "✓ Directory created");
            } else {
                Log.d(TAG, "✓ Directory exists");
            }

            // Step 7: Create file
            String fileName = "RAB_" + System.currentTimeMillis() + ".xlsx";
            File file = new File(outputDir, fileName);
            Log.d(TAG, "Step 7: Creating file: " + file.getAbsolutePath());
            Log.d(TAG, "Parent exists: " + file.getParentFile().exists());
            Log.d(TAG, "Parent writable: " + file.getParentFile().canWrite());

            // Step 8: Write workbook to file
            Log.d(TAG, "Step 8: Writing workbook to file...");
            try {
                fos = new FileOutputStream(file);
                workbook.write(fos);
                fos.flush();
                Log.d(TAG, "✓ Workbook written to file");
            } catch (IOException e) {
                Log.e(TAG, "✗ IOException while writing: " + e.getMessage(), e);
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException ignored) {}
                }
                workbook.close();
                return null;
            }

            // Step 9: Verify file
            Log.d(TAG, "Step 9: Verifying file...");
            if (!file.exists()) {
                Log.e(TAG, "✗ File does not exist after write!");
                return null;
            }

            long fileSize = file.length();
            Log.d(TAG, "File size: " + fileSize + " bytes");

            if (fileSize == 0) {
                Log.e(TAG, "✗ File size is 0 bytes!");
                return null;
            }

            Log.d(TAG, "=== EXCEL GENERATION SUCCESS ===");
            Log.d(TAG, "File: " + file.getAbsolutePath());
            Log.d(TAG, "Size: " + fileSize + " bytes");

            return file.getAbsolutePath();

        } catch (NoClassDefFoundError e) {
            Log.e(TAG, "✗ NoClassDefFoundError - Apache POI library not found!");
            Log.e(TAG, "Error: " + e.getMessage(), e);
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            Log.e(TAG, "✗ EXCEPTION during Excel generation");
            Log.e(TAG, "Error class: " + e.getClass().getName());
            Log.e(TAG, "Error message: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            // Close resources
            if (fos != null) {
                try {
                    fos.close();
                    Log.d(TAG, "✓ FileOutputStream closed");
                } catch (IOException e) {
                    Log.e(TAG, "✗ Error closing FileOutputStream: " + e.getMessage());
                }
            }

            if (workbook != null) {
                try {
                    workbook.close();
                    Log.d(TAG, "✓ Workbook closed");
                } catch (IOException e) {
                    Log.e(TAG, "✗ Error closing Workbook: " + e.getMessage());
                }
            }
        }
    }
}
