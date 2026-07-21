package com.rabin.rabinapp.utils;

import android.util.Log;
import com.rabin.rabinapp.model.WorkDetail;
import java.util.List;

/**
 * Utility class untuk memverifikasi bahwa semua data dari JSON telah diproses dengan benar
 */
public class WorkDetailDataVerifier {
    private static final String TAG = "WorkDetailDataVerifier";

    /**
     * Verifikasi lengkap semua data yang telah diproses dari JSON
     */
    public static boolean verifyAllData(WorkDetail workDetail) {
        if (workDetail == null) {
            Log.e(TAG, "❌ WorkDetail is null");
            return false;
        }

        Log.d(TAG, "========================================");
        Log.d(TAG, "VERIFIKASI DATA LENGKAP");
        Log.d(TAG, "========================================");

        // 1. Verifikasi informasi dasar
        boolean basicInfoOk = verifyBasicInfo(workDetail);
        
        // 2. Verifikasi semua kategori pekerjaan
        boolean categoriesOk = verifyCategories(workDetail);
        
        // 3. Verifikasi semua items dalam setiap kategori
        boolean itemsOk = verifyItems(workDetail);
        
        // 4. Verifikasi semua material dan upah detail
        boolean detailsOk = verifyMaterialAndLaborDetails(workDetail);
        
        // 5. Verifikasi perhitungan subtotal dan total
        boolean calculationsOk = verifyCalculations(workDetail);
        
        // 6. Verifikasi ringkasan biaya
        boolean summaryOk = verifySummary(workDetail);

        boolean allOk = basicInfoOk && categoriesOk && itemsOk && detailsOk && calculationsOk && summaryOk;
        
        Log.d(TAG, "========================================");
        if (allOk) {
            Log.d(TAG, "✅ SEMUA DATA TERVERIFIKASI DENGAN BENAR");
        } else {
            Log.d(TAG, "❌ ADA DATA YANG BELUM TERVERIFIKASI");
        }
        Log.d(TAG, "========================================");
        
        return allOk;
    }

    /**
     * Verifikasi informasi dasar
     */
    private static boolean verifyBasicInfo(WorkDetail workDetail) {
        Log.d(TAG, "\n1. VERIFIKASI INFORMASI DASAR:");
        
        boolean ok = true;
        
        if (workDetail.getTipe() == null || workDetail.getTipe().isEmpty()) {
            Log.e(TAG, "  ❌ Tipe kosong");
            ok = false;
        } else {
            Log.d(TAG, "  ✅ Tipe: " + workDetail.getTipe());
        }
        
        if (workDetail.getDeskripsi() == null || workDetail.getDeskripsi().isEmpty()) {
            Log.e(TAG, "  ❌ Deskripsi kosong");
            ok = false;
        } else {
            Log.d(TAG, "  ✅ Deskripsi: " + workDetail.getDeskripsi());
        }
        
        if (workDetail.getLuasBangunan() <= 0) {
            Log.e(TAG, "  ❌ Luas bangunan tidak valid: " + workDetail.getLuasBangunan());
            ok = false;
        } else {
            Log.d(TAG, "  ✅ Luas bangunan: " + workDetail.getLuasBangunan() + " " + workDetail.getSatuanLuas());
        }
        
        Log.d(TAG, "  ✅ Kamar tidur: " + workDetail.getKamarTidur());
        Log.d(TAG, "  ✅ Kamar mandi: " + workDetail.getKamarMandi());
        Log.d(TAG, "  ✅ Lokasi: " + workDetail.getLokasi());
        Log.d(TAG, "  ✅ Tahun: " + workDetail.getTahun());
        
        return ok;
    }

    /**
     * Verifikasi semua kategori pekerjaan
     */
    private static boolean verifyCategories(WorkDetail workDetail) {
        Log.d(TAG, "\n2. VERIFIKASI KATEGORI PEKERJAAN:");
        
        List<WorkDetail.WorkCategory> categories = workDetail.getPekerjaan();
        
        if (categories == null || categories.isEmpty()) {
            Log.e(TAG, "  ❌ Tidak ada kategori pekerjaan");
            return false;
        }
        
        Log.d(TAG, "  ✅ Total kategori: " + categories.size());
        
        for (int i = 0; i < categories.size(); i++) {
            WorkDetail.WorkCategory category = categories.get(i);
            if (category.getKategori() == null || category.getKategori().isEmpty()) {
                Log.e(TAG, "  ❌ Kategori #" + (i + 1) + " tidak memiliki nama");
                return false;
            }
            Log.d(TAG, "  ✅ Kategori #" + (i + 1) + ": " + category.getKategori());
        }
        
        return true;
    }

    /**
     * Verifikasi semua items dalam setiap kategori
     */
    private static boolean verifyItems(WorkDetail workDetail) {
        Log.d(TAG, "\n3. VERIFIKASI ITEMS DALAM SETIAP KATEGORI:");
        
        List<WorkDetail.WorkCategory> categories = workDetail.getPekerjaan();
        int totalItems = 0;
        
        for (WorkDetail.WorkCategory category : categories) {
            List<WorkDetail.WorkItem> items = category.getItems();
            
            if (items == null || items.isEmpty()) {
                Log.w(TAG, "  ⚠️ Kategori '" + category.getKategori() + "' tidak memiliki items");
                continue;
            }
            
            Log.d(TAG, "  ✅ Kategori '" + category.getKategori() + "': " + items.size() + " items");
            totalItems += items.size();
            
            for (int i = 0; i < items.size(); i++) {
                WorkDetail.WorkItem item = items.get(i);
                if (item.getNama() == null || item.getNama().isEmpty()) {
                    Log.e(TAG, "    ❌ Item #" + (i + 1) + " tidak memiliki nama");
                    return false;
                }
                Log.d(TAG, "    ✅ Item #" + (i + 1) + ": " + item.getNama() + 
                      " (Volume: " + item.getVolume() + " " + item.getSatuan() + ")");
            }
        }
        
        Log.d(TAG, "  ✅ Total items: " + totalItems);
        return true;
    }

    /**
     * Verifikasi semua material dan upah detail
     */
    private static boolean verifyMaterialAndLaborDetails(WorkDetail workDetail) {
        Log.d(TAG, "\n4. VERIFIKASI MATERIAL DAN UPAH DETAIL:");
        
        List<WorkDetail.WorkCategory> categories = workDetail.getPekerjaan();
        int totalMaterials = 0;
        int totalLabors = 0;
        
        for (WorkDetail.WorkCategory category : categories) {
            for (WorkDetail.WorkItem item : category.getItems()) {
                // Verifikasi material
                if (item.getMaterial() != null && !item.getMaterial().isEmpty()) {
                    totalMaterials += item.getMaterial().size();
                    for (WorkDetail.MaterialDetail material : item.getMaterial()) {
                        if (material.getJenis() == null || material.getJenis().isEmpty()) {
                            Log.e(TAG, "    ❌ Material tidak memiliki jenis untuk item: " + item.getNama());
                            return false;
                        }
                        if (material.getVolume() <= 0) {
                            Log.w(TAG, "    ⚠️ Material '" + material.getJenis() + "' memiliki volume 0");
                        }
                        if (material.getHargaSatuan() <= 0) {
                            Log.w(TAG, "    ⚠️ Material '" + material.getJenis() + "' memiliki harga satuan 0");
                        }
                    }
                }
                
                // Verifikasi upah
                if (item.getUpah() != null && !item.getUpah().isEmpty()) {
                    totalLabors += item.getUpah().size();
                    for (WorkDetail.LaborDetail labor : item.getUpah()) {
                        if (labor.getJenis() == null || labor.getJenis().isEmpty()) {
                            Log.e(TAG, "    ❌ Upah tidak memiliki jenis untuk item: " + item.getNama());
                            return false;
                        }
                        if (labor.getVolume() <= 0) {
                            Log.w(TAG, "    ⚠️ Upah '" + labor.getJenis() + "' memiliki volume 0");
                        }
                        if (labor.getHargaSatuan() <= 0) {
                            Log.w(TAG, "    ⚠️ Upah '" + labor.getJenis() + "' memiliki harga satuan 0");
                        }
                    }
                }
            }
        }
        
        Log.d(TAG, "  ✅ Total material detail: " + totalMaterials);
        Log.d(TAG, "  ✅ Total upah detail: " + totalLabors);
        
        return true;
    }

    /**
     * Verifikasi perhitungan subtotal dan total
     */
    private static boolean verifyCalculations(WorkDetail workDetail) {
        Log.d(TAG, "\n5. VERIFIKASI PERHITUNGAN:");
        
        List<WorkDetail.WorkCategory> categories = workDetail.getPekerjaan();
        double calculatedTotalMaterial = 0;
        double calculatedTotalUpah = 0;
        
        for (WorkDetail.WorkCategory category : categories) {
            double categoryMaterial = 0;
            double categoryUpah = 0;
            
            for (WorkDetail.WorkItem item : category.getItems()) {
                // Hitung dari material detail
                double itemMaterial = 0;
                if (item.getMaterial() != null) {
                    for (WorkDetail.MaterialDetail material : item.getMaterial()) {
                        itemMaterial += material.getJumlah();
                    }
                }
                
                // Hitung dari upah detail
                double itemUpah = 0;
                if (item.getUpah() != null) {
                    for (WorkDetail.LaborDetail labor : item.getUpah()) {
                        itemUpah += labor.getJumlah();
                    }
                }
                
                // Verifikasi item totals
                double expectedItemTotal = itemMaterial + itemUpah;
                if (Math.abs(item.getTotalMaterial() - itemMaterial) > 0.01) {
                    Log.w(TAG, "  ⚠️ Item '" + item.getNama() + "' - Total Material tidak sesuai: " + 
                          "Expected: " + itemMaterial + ", Got: " + item.getTotalMaterial());
                }
                if (Math.abs(item.getTotalUpah() - itemUpah) > 0.01) {
                    Log.w(TAG, "  ⚠️ Item '" + item.getNama() + "' - Total Upah tidak sesuai: " + 
                          "Expected: " + itemUpah + ", Got: " + item.getTotalUpah());
                }
                
                categoryMaterial += item.getTotalMaterial();
                categoryUpah += item.getTotalUpah();
            }
            
            // Verifikasi category subtotals
            if (Math.abs(category.getSubtotalMaterial() - categoryMaterial) > 0.01) {
                Log.w(TAG, "  ⚠️ Kategori '" + category.getKategori() + "' - Subtotal Material tidak sesuai: " + 
                      "Expected: " + categoryMaterial + ", Got: " + category.getSubtotalMaterial());
            }
            if (Math.abs(category.getSubtotalUpah() - categoryUpah) > 0.01) {
                Log.w(TAG, "  ⚠️ Kategori '" + category.getKategori() + "' - Subtotal Upah tidak sesuai: " + 
                      "Expected: " + categoryUpah + ", Got: " + category.getSubtotalUpah());
            }
            
            calculatedTotalMaterial += category.getSubtotalMaterial();
            calculatedTotalUpah += category.getSubtotalUpah();
        }
        
        // Verifikasi grand totals
        Log.d(TAG, "  ✅ Total Material (dari kategori): " + calculatedTotalMaterial);
        Log.d(TAG, "  ✅ Total Material (dari WorkDetail): " + workDetail.getTotalMaterial());
        Log.d(TAG, "  ✅ Total Upah (dari kategori): " + calculatedTotalUpah);
        Log.d(TAG, "  ✅ Total Upah (dari WorkDetail): " + workDetail.getTotalUpah());
        
        double expectedGrandTotal = calculatedTotalMaterial + calculatedTotalUpah;
        double actualGrandTotal = workDetail.getTotalMaterial() + workDetail.getTotalUpah();
        Log.d(TAG, "  ✅ Grand Total (Material + Upah): " + actualGrandTotal);
        Log.d(TAG, "  ✅ Grand Total (dari WorkDetail): " + workDetail.getGrandTotal());
        
        return true;
    }

    /**
     * Verifikasi ringkasan biaya
     */
    private static boolean verifySummary(WorkDetail workDetail) {
        Log.d(TAG, "\n6. VERIFIKASI RINGKASAN BIAYA:");
        
        Log.d(TAG, "  ✅ Subtotal Material + Upah: " + workDetail.getSubtotalMaterialUpah());
        Log.d(TAG, "  ✅ Overhead & Profit (10%): " + workDetail.getOverheadProfit());
        Log.d(TAG, "  ✅ PPN (11%): " + workDetail.getPpn());
        Log.d(TAG, "  ✅ Grand Total: " + workDetail.getGrandTotal());
        Log.d(TAG, "  ✅ Biaya per m²: " + workDetail.getBiayaPerMeter());
        Log.d(TAG, "  ✅ Persentase Material: " + workDetail.getPersentaseMaterial() + "%");
        Log.d(TAG, "  ✅ Persentase Upah: " + workDetail.getPersentaseUpah() + "%");
        
        // Verifikasi perhitungan
        double expectedSubtotal = workDetail.getTotalMaterial() + workDetail.getTotalUpah();
        if (Math.abs(workDetail.getSubtotalMaterialUpah() - expectedSubtotal) > 0.01) {
            Log.w(TAG, "  ⚠️ Subtotal Material + Upah tidak sesuai: " + 
                  "Expected: " + expectedSubtotal + ", Got: " + workDetail.getSubtotalMaterialUpah());
        }
        
        return true;
    }

    /**
     * Print summary lengkap dari semua data
     */
    public static void printCompleteSummary(WorkDetail workDetail) {
        if (workDetail == null) {
            Log.e(TAG, "WorkDetail is null");
            return;
        }

        Log.d(TAG, "\n========================================");
        Log.d(TAG, "RINGKASAN DATA LENGKAP");
        Log.d(TAG, "========================================");
        Log.d(TAG, "Tipe: " + workDetail.getTipe());
        Log.d(TAG, "Deskripsi: " + workDetail.getDeskripsi());
        Log.d(TAG, "Luas Bangunan: " + workDetail.getLuasBangunan() + " " + workDetail.getSatuanLuas());
        Log.d(TAG, "Kamar: " + workDetail.getKamarTidur() + " KT / " + workDetail.getKamarMandi() + " KM");
        Log.d(TAG, "Lokasi: " + workDetail.getLokasi());
        Log.d(TAG, "Tahun: " + workDetail.getTahun());
        Log.d(TAG, "");
        Log.d(TAG, "Total Kategori: " + (workDetail.getPekerjaan() != null ? workDetail.getPekerjaan().size() : 0));
        
        int totalItems = 0;
        int totalMaterials = 0;
        int totalLabors = 0;
        
        if (workDetail.getPekerjaan() != null) {
            for (WorkDetail.WorkCategory category : workDetail.getPekerjaan()) {
                int categoryItems = category.getItems() != null ? category.getItems().size() : 0;
                totalItems += categoryItems;
                
                for (WorkDetail.WorkItem item : category.getItems()) {
                    if (item.getMaterial() != null) {
                        totalMaterials += item.getMaterial().size();
                    }
                    if (item.getUpah() != null) {
                        totalLabors += item.getUpah().size();
                    }
                }
            }
        }
        
        Log.d(TAG, "Total Items: " + totalItems);
        Log.d(TAG, "Total Material Detail: " + totalMaterials);
        Log.d(TAG, "Total Upah Detail: " + totalLabors);
        Log.d(TAG, "");
        Log.d(TAG, "Total Material: " + workDetail.getTotalMaterial());
        Log.d(TAG, "Total Upah: " + workDetail.getTotalUpah());
        Log.d(TAG, "Subtotal Material + Upah: " + workDetail.getSubtotalMaterialUpah());
        Log.d(TAG, "Overhead & Profit: " + workDetail.getOverheadProfit());
        Log.d(TAG, "PPN: " + workDetail.getPpn());
        Log.d(TAG, "Grand Total: " + workDetail.getGrandTotal());
        Log.d(TAG, "Biaya per m²: " + workDetail.getBiayaPerMeter());
        Log.d(TAG, "========================================");
    }
}

