package com.rabin.rabinapp.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import com.rabin.rabinapp.model.WorkDetail;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WorkDetailExcelGenerator {
    private static final String TAG = "WorkDetailExcelGenerator";

    public static String generateExcel(Context context, WorkDetail workDetail) {
        Workbook workbook = null;
        FileOutputStream fos = null;

        try {
            Log.d(TAG, "Starting Excel generation for type: " + workDetail.getTipe());

            workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("RAB Detail Tipe " + workDetail.getTipe());

            // Create styles
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle categoryStyle = workbook.createCellStyle();
            Font categoryFont = workbook.createFont();
            categoryFont.setBold(true);
            categoryFont.setFontHeightInPoints((short) 11);
            categoryStyle.setFont(categoryFont);
            categoryStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            categoryStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle itemStyle = workbook.createCellStyle();
            Font itemFont = workbook.createFont();
            itemFont.setBold(true);
            itemFont.setFontHeightInPoints((short) 10);
            itemStyle.setFont(itemFont);

            CellStyle normalStyle = workbook.createCellStyle();
            normalStyle.setBorderBottom(BorderStyle.THIN);
            normalStyle.setBorderTop(BorderStyle.THIN);
            normalStyle.setBorderLeft(BorderStyle.THIN);
            normalStyle.setBorderRight(BorderStyle.THIN);

            CellStyle numberStyle = workbook.createCellStyle();
            numberStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
            numberStyle.setBorderBottom(BorderStyle.THIN);
            numberStyle.setBorderTop(BorderStyle.THIN);
            numberStyle.setBorderLeft(BorderStyle.THIN);
            numberStyle.setBorderRight(BorderStyle.THIN);

            int rowNum = 0;

            // Title
            Row titleRow = sheet.createRow(rowNum++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("LAPORAN DETAIL RAB TIPE " + workDetail.getTipe());
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));
            rowNum++;

            // Basic Info
            Row infoRow1 = sheet.createRow(rowNum++);
            infoRow1.createCell(0).setCellValue("Deskripsi:");
            infoRow1.createCell(1).setCellValue(workDetail.getDeskripsi());
            sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 1, 6));

            Row infoRow2 = sheet.createRow(rowNum++);
            infoRow2.createCell(0).setCellValue("Luas Bangunan:");
            infoRow2.createCell(1).setCellValue(workDetail.getLuasBangunan() + " " + workDetail.getSatuanLuas());
            infoRow2.createCell(3).setCellValue("Kamar Tidur:");
            infoRow2.createCell(4).setCellValue(workDetail.getKamarTidur());
            infoRow2.createCell(5).setCellValue("Kamar Mandi:");
            infoRow2.createCell(6).setCellValue(workDetail.getKamarMandi());

            Row infoRow3 = sheet.createRow(rowNum++);
            infoRow3.createCell(0).setCellValue("Lokasi:");
            infoRow3.createCell(1).setCellValue(workDetail.getLokasi());
            infoRow3.createCell(3).setCellValue("Tahun:");
            infoRow3.createCell(4).setCellValue(workDetail.getTahun());
            rowNum++;

            // Work Categories
            for (WorkDetail.WorkCategory category : workDetail.getPekerjaan()) {
                // Category Header
                Row categoryRow = sheet.createRow(rowNum++);
                Cell categoryCell = categoryRow.createCell(0);
                categoryCell.setCellValue(category.getKategori());
                categoryCell.setCellStyle(categoryStyle);
                sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 6));

                // Item Header
                Row itemHeaderRow = sheet.createRow(rowNum++);
                itemHeaderRow.createCell(0).setCellValue("Nama Pekerjaan");
                itemHeaderRow.createCell(1).setCellValue("Volume");
                itemHeaderRow.createCell(2).setCellValue("Material");
                itemHeaderRow.createCell(3).setCellValue("Upah");
                itemHeaderRow.createCell(4).setCellValue("Total Material");
                itemHeaderRow.createCell(5).setCellValue("Total Upah");
                itemHeaderRow.createCell(6).setCellValue("Total");
                for (int i = 0; i < 7; i++) {
                    itemHeaderRow.getCell(i).setCellStyle(headerStyle);
                }

                // Work Items
                for (WorkDetail.WorkItem item : category.getItems()) {
                    Row itemRow = sheet.createRow(rowNum++);
                    itemRow.createCell(0).setCellValue(item.getNama());
                    itemRow.createCell(1).setCellValue(item.getVolume() + " " + item.getSatuan());

                    // Materials detail
                    StringBuilder materialText = new StringBuilder();
                    if (item.getMaterial() != null && !item.getMaterial().isEmpty()) {
                        for (WorkDetail.MaterialDetail material : item.getMaterial()) {
                            if (materialText.length() > 0) materialText.append("\n");
                            materialText.append(material.getJenis())
                                    .append(": ").append(material.getVolume()).append(" ").append(material.getSatuan())
                                    .append(" x ").append(CurrencyFormatter.format(material.getHargaSatuan()))
                                    .append(" = ").append(CurrencyFormatter.format(material.getJumlah()));
                        }
                    }
                    itemRow.createCell(2).setCellValue(materialText.toString());

                    // Labors detail
                    StringBuilder laborText = new StringBuilder();
                    if (item.getUpah() != null && !item.getUpah().isEmpty()) {
                        for (WorkDetail.LaborDetail labor : item.getUpah()) {
                            if (laborText.length() > 0) laborText.append("\n");
                            laborText.append(labor.getJenis())
                                    .append(": ").append(labor.getVolume()).append(" ").append(labor.getSatuan())
                                    .append(" x ").append(CurrencyFormatter.format(labor.getHargaSatuan()))
                                    .append(" = ").append(CurrencyFormatter.format(labor.getJumlah()));
                        }
                    }
                    itemRow.createCell(3).setCellValue(laborText.toString());

                    // Totals
                    Cell totalMaterialCell = itemRow.createCell(4);
                    totalMaterialCell.setCellValue(item.getTotalMaterial());
                    totalMaterialCell.setCellStyle(numberStyle);

                    Cell totalUpahCell = itemRow.createCell(5);
                    totalUpahCell.setCellValue(item.getTotalUpah());
                    totalUpahCell.setCellStyle(numberStyle);

                    Cell totalCell = itemRow.createCell(6);
                    totalCell.setCellValue(item.getTotal());
                    totalCell.setCellStyle(numberStyle);
                }

                // Category Subtotal
                Row subtotalRow = sheet.createRow(rowNum++);
                subtotalRow.createCell(0).setCellValue("Subtotal " + category.getKategori());
                Cell subtotalMaterialCell = subtotalRow.createCell(4);
                subtotalMaterialCell.setCellValue(category.getSubtotalMaterial());
                subtotalMaterialCell.setCellStyle(numberStyle);
                Cell subtotalUpahCell = subtotalRow.createCell(5);
                subtotalUpahCell.setCellValue(category.getSubtotalUpah());
                subtotalUpahCell.setCellStyle(numberStyle);
                Cell subtotalCell = subtotalRow.createCell(6);
                subtotalCell.setCellValue(category.getSubtotal());
                subtotalCell.setCellStyle(numberStyle);
                rowNum++;
            }

            // Ringkasan Biaya Lengkap
            rowNum++; // Empty row
            Row summaryHeaderRow = sheet.createRow(rowNum++);
            Cell summaryHeaderCell = summaryHeaderRow.createCell(0);
            summaryHeaderCell.setCellValue("RINGKASAN BIAYA");
            summaryHeaderCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 6));
            
            // Total Material
            Row totalMaterialRow = sheet.createRow(rowNum++);
            totalMaterialRow.createCell(0).setCellValue("Total Material");
            Cell totalMaterialCell = totalMaterialRow.createCell(6);
            totalMaterialCell.setCellValue(workDetail.getTotalMaterial());
            totalMaterialCell.setCellStyle(numberStyle);
            
            // Total Upah
            Row totalUpahRow = sheet.createRow(rowNum++);
            totalUpahRow.createCell(0).setCellValue("Total Upah");
            Cell totalUpahCell = totalUpahRow.createCell(6);
            totalUpahCell.setCellValue(workDetail.getTotalUpah());
            totalUpahCell.setCellStyle(numberStyle);
            
            // Subtotal Material + Upah
            Row subtotalMaterialUpahRow = sheet.createRow(rowNum++);
            subtotalMaterialUpahRow.createCell(0).setCellValue("Subtotal Material + Upah");
            Cell subtotalMaterialUpahCell = subtotalMaterialUpahRow.createCell(6);
            subtotalMaterialUpahCell.setCellValue(workDetail.getSubtotalMaterialUpah());
            subtotalMaterialUpahCell.setCellStyle(numberStyle);
            
            rowNum++; // Empty row
            
            // Overhead & Profit
            Row overheadRow = sheet.createRow(rowNum++);
            overheadRow.createCell(0).setCellValue("Overhead & Profit (10%)");
            Cell overheadCell = overheadRow.createCell(6);
            overheadCell.setCellValue(workDetail.getOverheadProfit());
            overheadCell.setCellStyle(numberStyle);
            
            // PPN
            Row ppnRow = sheet.createRow(rowNum++);
            ppnRow.createCell(0).setCellValue("PPN (11%)");
            Cell ppnCell = ppnRow.createCell(6);
            ppnCell.setCellValue(workDetail.getPpn());
            ppnCell.setCellStyle(numberStyle);
            
            rowNum++; // Empty row
            
            // Grand Total
            Row grandTotalRow = sheet.createRow(rowNum++);
            Cell grandTotalLabelCell = grandTotalRow.createCell(0);
            grandTotalLabelCell.setCellValue("GRAND TOTAL");
            grandTotalLabelCell.setCellStyle(headerStyle);
            Cell grandTotalCell = grandTotalRow.createCell(6);
            grandTotalCell.setCellValue(workDetail.getGrandTotal());
            grandTotalCell.setCellStyle(headerStyle);
            
            // Biaya per m²
            Row biayaPerMeterRow = sheet.createRow(rowNum++);
            biayaPerMeterRow.createCell(0).setCellValue("Biaya per m²");
            Cell biayaPerMeterCell = biayaPerMeterRow.createCell(6);
            biayaPerMeterCell.setCellValue(workDetail.getBiayaPerMeter());
            biayaPerMeterCell.setCellStyle(numberStyle);
            
            // Persentase
            Row persentaseRow = sheet.createRow(rowNum++);
            persentaseRow.createCell(0).setCellValue("Persentase Material: " + workDetail.getPersentaseMaterial() + "%");
            persentaseRow.createCell(3).setCellValue("Persentase Upah: " + workDetail.getPersentaseUpah() + "%");

            // Set column widths manually (autoSizeColumn requires AWT which is not available on Android)
            try {
                sheet.setColumnWidth(0, 20000); // Nama Pekerjaan - 20 characters
                sheet.setColumnWidth(1, 8000);  // Volume - 8 characters
                sheet.setColumnWidth(2, 15000); // Material - 15 characters
                sheet.setColumnWidth(3, 15000); // Upah - 15 characters
                sheet.setColumnWidth(4, 12000); // Total Material - 12 characters
                sheet.setColumnWidth(5, 12000); // Total Upah - 12 characters
                sheet.setColumnWidth(6, 12000); // Total - 12 characters
            } catch (Exception e) {
                Log.w(TAG, "Failed to set column widths: " + e.getMessage());
                // Continue anyway - columns will use default width
            }

            // Save file
            File outputDir;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                File baseDir = context.getExternalFilesDir(null);
                if (baseDir == null) {
                    Log.e(TAG, "External files dir is null");
                    workbook.close();
                    return null;
                }
                outputDir = new File(baseDir, "Download");
            } else {
                outputDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            }

            if (outputDir == null) {
                Log.e(TAG, "Output directory is null");
                workbook.close();
                return null;
            }

            if (!outputDir.exists()) {
                boolean created = outputDir.mkdirs();
                if (!created) {
                    Log.e(TAG, "Failed to create directory: " + outputDir.getAbsolutePath());
                    workbook.close();
                    return null;
                }
            }

            String fileName = "RAB_Detail_Tipe_" + workDetail.getTipe() + "_" + System.currentTimeMillis() + ".xlsx";
            File file = new File(outputDir, fileName);

            fos = new FileOutputStream(file);
            workbook.write(fos);
            fos.flush();

            Log.d(TAG, "Excel saved to: " + file.getAbsolutePath());
            return file.getAbsolutePath();

        } catch (Exception e) {
            Log.e(TAG, "Error generating Excel: " + e.getMessage(), e);
            return null;
        } finally {
            try {
                if (fos != null) {
                    fos.close();
                }
                if (workbook != null) {
                    workbook.close();
                }
            } catch (IOException e) {
                Log.e(TAG, "Error closing resources: " + e.getMessage(), e);
            }
        }
    }
}

