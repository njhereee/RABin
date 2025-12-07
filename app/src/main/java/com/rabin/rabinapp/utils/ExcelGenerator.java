package com.rabin.rabinapp.utils;

import android.content.Context;
import android.os.Environment;
import android.content.Context;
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
    public static String generateExcel(Context context, String projectName, List<SummaryItem> items, double total) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("RAB Summary");

        // Create styles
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

        int rowNum = 0;

        // Title
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("RAB Summary");
        titleCell.setCellStyle(titleStyle);
        rowNum++;

        // Project name
        Row projectRow = sheet.createRow(rowNum++);
        projectRow.createCell(0).setCellValue("Project: " + projectName);
        rowNum++;

        // Date
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        Row dateRow = sheet.createRow(rowNum++);
        dateRow.createCell(0).setCellValue("Date: " + sdf.format(new Date()));
        rowNum++;

        // Header row
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"Item", "Unit", "Qty", "Price", "Subtotal"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data rows
        for (SummaryItem item : items) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(item.getName());
            row.createCell(1).setCellValue(item.getUnit());
            row.createCell(2).setCellValue(item.getQuantity());
            row.createCell(3).setCellValue(item.getUnitPrice());
            row.createCell(4).setCellValue(item.getSubtotal());
        }

        rowNum++;
        // Total row
        Row totalRow = sheet.createRow(rowNum);
        Cell totalLabelCell = totalRow.createCell(3);
        totalLabelCell.setCellValue("TOTAL:");
        totalLabelCell.setCellStyle(headerStyle);
        Cell totalValueCell = totalRow.createCell(4);
        totalValueCell.setCellValue(total);
        totalValueCell.setCellStyle(headerStyle);

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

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
        String fileName = "RAB_" + System.currentTimeMillis() + ".xlsx";
        File file = new File(outputDir, fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            workbook.write(fos);
            workbook.close();
            fos.close();
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            try {
                workbook.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            return null;
        }
    }
}

