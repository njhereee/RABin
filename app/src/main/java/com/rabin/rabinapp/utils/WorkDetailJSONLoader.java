package com.rabin.rabinapp.utils;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.rabin.rabinapp.model.WorkDetail;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class WorkDetailJSONLoader {
    private static final String TAG = "WorkDetailJSONLoader";
    private static Gson gson = new Gson();

    /**
     * Load work detail from JSON file by type number
     */
    public static WorkDetail loadWorkDetail(Context context, String typeNumber, String location) {
        InputStream is = null;
        BufferedReader reader = null;

        try {
            String fileName = "RAB_Detail_Material_Upah_Tipe_" + typeNumber + ".json";
            Log.d(TAG, "========================================");
            Log.d(TAG, "LOADING WORK DETAIL FOR TYPE: " + typeNumber);
            Log.d(TAG, "Location: " + location);
            Log.d(TAG, "Base file name: " + fileName);
            Log.d(TAG, "========================================");

            boolean isRiau = "Riau".equalsIgnoreCase(location);

            // ==========================
            //  PILIH SUMBER BERDASARKAN LOKASI
            // ==========================

            if (isRiau) {
                // ---------- RIAU ----------
                // Riau pakai file di assets/tipe/
                try {
                    is = context.getAssets().open("tipe/" + fileName);
                    Log.d(TAG, "✅ [RIAU] File found in assets: tipe/" + fileName);
                } catch (Exception e) {
                    Log.w(TAG, "⚠️ [RIAU] File NOT found in assets/tipe, try res/raw as fallback...");

                    // fallback: coba res/raw (kalau kamu nanti punya versi Riau di raw)
                    String resourceName = "rab_detail_material_upah_tipe_" + typeNumber.toLowerCase();
                    int resId = context.getResources().getIdentifier(
                            resourceName,
                            "raw",
                            context.getPackageName()
                    );

                    if (resId != 0) {
                        is = context.getResources().openRawResource(resId);
                        Log.d(TAG, "✅ [RIAU] Fallback file found in res/raw: " + resourceName);
                    } else {
                        Log.e(TAG, "❌ [RIAU] File not found in assets/tipe or res/raw for type " + typeNumber);
                        return null;
                    }
                }
            } else {
                // ---------- JAKARTA / DEFAULT ----------
                // Jakarta pakai file di res/raw dulu
                String resourceName = "rab_detail_material_upah_tipe_" + typeNumber.toLowerCase();
                int resId = context.getResources().getIdentifier(
                        resourceName,
                        "raw",
                        context.getPackageName()
                );

                if (resId != 0) {
                    is = context.getResources().openRawResource(resId);
                    Log.d(TAG, "✅ [JKT] File found in res/raw: " + resourceName + " (resId: " + resId + ")");
                } else {
                    Log.w(TAG, "⚠️ [JKT] File NOT found in res/raw, try assets/tipe as fallback...");

                    try {
                        is = context.getAssets().open("tipe/" + fileName);
                        Log.d(TAG, "✅ [JKT] Fallback file found in assets: tipe/" + fileName);
                    } catch (Exception e2) {
                        Log.e(TAG, "❌ [JKT] File not found in res/raw or assets/tipe for type " + typeNumber);
                        return null;
                    }
                }
            }

            if (is == null) {
                Log.e(TAG, "❌ InputStream is null - cannot read file");
                return null;
            }

            // ==========================
            //  BACA FILE JSON
            // ==========================

            reader = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8)
            );

            StringBuilder jsonContent = new StringBuilder();
            String line;
            int lineCount = 0;
            while ((line = reader.readLine()) != null) {
                jsonContent.append(line).append("\n");
                lineCount++;
            }
            reader.close();
            is.close();

            Log.d(TAG, "✅ JSON file loaded successfully. Lines: " + lineCount +
                    ", Size: " + jsonContent.length() + " characters");

            // Parse JSON
            JsonObject jsonObject = gson.fromJson(jsonContent.toString(), JsonObject.class);

            if (jsonObject == null) {
                Log.e(TAG, "❌ Failed to parse JSON - jsonObject is null");
                return null;
            }

            Log.d(TAG, "✅ JSON parsed successfully");
            Log.d(TAG, "Has 'pekerjaan': " + jsonObject.has("pekerjaan"));
            if (jsonObject.has("pekerjaan")) {
                JsonArray pekerjaanArray = jsonObject.getAsJsonArray("pekerjaan");
                Log.d(TAG, "Pekerjaan array size: " + (pekerjaanArray != null ? pekerjaanArray.size() : 0));
            }

            WorkDetail result = parseWorkDetailJSON(jsonObject, location);

            if (result != null && result.getPekerjaan() != null) {
                Log.d(TAG, "✅ WorkDetail created with " + result.getPekerjaan().size() + " categories");
            } else {
                Log.e(TAG, "❌ WorkDetail is null or has no pekerjaan");
            }

            return result;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error loading work detail: " + e.getMessage(), e);
            e.printStackTrace();
            if (reader != null) {
                try { reader.close(); } catch (Exception ex) {}
            }
            if (is != null) {
                try { is.close(); } catch (Exception ex) {}
            }
            return null;
        }
    }

    /**
     * Parse JSON object to WorkDetail
     */
    private static WorkDetail parseWorkDetailJSON(JsonObject jsonObject, String location) {
        try {
            WorkDetail workDetail = new WorkDetail();

            // ========== metadata ==========
            if (jsonObject.has("metadata")) {
                JsonObject metadata = jsonObject.getAsJsonObject("metadata");
                workDetail.setLokasi(metadata.has("lokasi") ? metadata.get("lokasi").getAsString() : location);
                workDetail.setTahun(metadata.has("tahun") ? metadata.get("tahun").getAsString() : "");
                workDetail.setMataUang(metadata.has("mata_uang") ? metadata.get("mata_uang").getAsString() : "IDR");
            } else {
                workDetail.setLokasi(location);
                workDetail.setMataUang("IDR");
            }

            // ========== basic info ==========
            workDetail.setTipe(jsonObject.has("tipe") ? jsonObject.get("tipe").getAsString() : "");
            workDetail.setLuasBangunan(jsonObject.has("luas_bangunan") ? jsonObject.get("luas_bangunan").getAsDouble() : 0);
            workDetail.setSatuanLuas(jsonObject.has("satuan_luas") ? jsonObject.get("satuan_luas").getAsString() : "m²");
            workDetail.setDeskripsi(jsonObject.has("deskripsi") ? jsonObject.get("deskripsi").getAsString() : "");

            // ========== spesifikasi ==========
            if (jsonObject.has("spesifikasi")) {
                JsonObject spesifikasi = jsonObject.getAsJsonObject("spesifikasi");
                workDetail.setKamarTidur(spesifikasi.has("kamar_tidur") ? spesifikasi.get("kamar_tidur").getAsInt() : 0);
                workDetail.setKamarMandi(spesifikasi.has("kamar_mandi") ? spesifikasi.get("kamar_mandi").getAsInt() : 0);
            }

            // ========== pekerjaan (kategori + item) ==========
            if (jsonObject.has("pekerjaan")) {
                JsonArray pekerjaanArray = jsonObject.getAsJsonArray("pekerjaan");
                Log.d(TAG, "========================================");
                Log.d(TAG, "PARSING PEKERJAAN ARRAY");
                Log.d(TAG, "Found " + pekerjaanArray.size() + " categories in pekerjaan array");
                Log.d(TAG, "========================================");

                int categoryIndex = 0;
                for (JsonElement pekerjaanElement : pekerjaanArray) {
                    categoryIndex++;
                    try {
                        JsonObject pekerjaanObj = pekerjaanElement.getAsJsonObject();
                        WorkDetail.WorkCategory category = new WorkDetail.WorkCategory();

                        String kategoriName = pekerjaanObj.has("kategori") ? pekerjaanObj.get("kategori").getAsString() : "";
                        category.setKategori(kategoriName);
                        Log.d(TAG, "========================================");
                        Log.d(TAG, "Processing category #" + categoryIndex + ": " + kategoriName);
                        Log.d(TAG, "========================================");

                        double jsonSubtotalMaterial = pekerjaanObj.has("subtotal_material") ? pekerjaanObj.get("subtotal_material").getAsDouble() : 0;
                        double jsonSubtotalUpah = pekerjaanObj.has("subtotal_upah") ? pekerjaanObj.get("subtotal_upah").getAsDouble() : 0;
                        double jsonSubtotal = pekerjaanObj.has("subtotal") ? pekerjaanObj.get("subtotal").getAsDouble() : 0;

                        double calculatedSubtotalMaterial = 0;
                        double calculatedSubtotalUpah = 0;
                        double calculatedSubtotal = 0;

                        if (pekerjaanObj.has("items")) {
                            JsonArray itemsArray = pekerjaanObj.getAsJsonArray("items");
                            Log.d(TAG, "Category '" + category.getKategori() + "' has " + itemsArray.size() + " items");

                            int itemIndex = 0;
                            for (JsonElement itemElement : itemsArray) {
                                itemIndex++;
                                try {
                                    JsonObject itemObj = itemElement.getAsJsonObject();
                                    WorkDetail.WorkItem workItem = new WorkDetail.WorkItem();

                                    String itemName = itemObj.has("nama") ? itemObj.get("nama").getAsString() : "";
                                    workItem.setNama(itemName);
                                    workItem.setSatuan(itemObj.has("satuan") ? itemObj.get("satuan").getAsString() : "");
                                    workItem.setVolume(itemObj.has("volume") ? itemObj.get("volume").getAsDouble() : 0);

                                    Log.d(TAG, "  Processing item #" + itemIndex + ": " + itemName);

                                    double jsonTotalMaterial = itemObj.has("total_material") ? itemObj.get("total_material").getAsDouble() : 0;
                                    double jsonTotalUpah = itemObj.has("total_upah") ? itemObj.get("total_upah").getAsDouble() : 0;
                                    double jsonTotal = itemObj.has("total") ? itemObj.get("total").getAsDouble() : 0;

                                    // --- material ---
                                    if (itemObj.has("material")) {
                                        JsonArray materialArray = itemObj.getAsJsonArray("material");
                                        Log.d(TAG, "    Item '" + itemName + "' has " + materialArray.size() + " materials");
                                        for (JsonElement materialElement : materialArray) {
                                            JsonObject materialObj = materialElement.getAsJsonObject();
                                            WorkDetail.MaterialDetail material = new WorkDetail.MaterialDetail();

                                            material.setJenis(materialObj.has("jenis") ? materialObj.get("jenis").getAsString() : "");
                                            material.setVolume(materialObj.has("volume") ? materialObj.get("volume").getAsDouble() : 0);
                                            material.setSatuan(materialObj.has("satuan") ? materialObj.get("satuan").getAsString() : "");
                                            material.setHargaSatuan(materialObj.has("harga_satuan") ? materialObj.get("harga_satuan").getAsDouble() : 0);

                                            if (materialObj.has("jumlah")) {
                                                material.setJumlah(materialObj.get("jumlah").getAsDouble());
                                            } else {
                                                material.setJumlah(material.getVolume() * material.getHargaSatuan());
                                            }

                                            workItem.getMaterial().add(material);
                                        }
                                    }

                                    // --- upah ---
                                    if (itemObj.has("upah")) {
                                        JsonArray upahArray = itemObj.getAsJsonArray("upah");
                                        Log.d(TAG, "    Item '" + itemName + "' has " + upahArray.size() + " labors");
                                        for (JsonElement upahElement : upahArray) {
                                            JsonObject upahObj = upahElement.getAsJsonObject();
                                            WorkDetail.LaborDetail labor = new WorkDetail.LaborDetail();

                                            labor.setJenis(upahObj.has("jenis") ? upahObj.get("jenis").getAsString() : "");
                                            labor.setVolume(upahObj.has("volume") ? upahObj.get("volume").getAsDouble() : 0);
                                            labor.setSatuan(upahObj.has("satuan") ? upahObj.get("satuan").getAsString() : "");
                                            labor.setHargaSatuan(upahObj.has("harga_satuan") ? upahObj.get("harga_satuan").getAsDouble() : 0);

                                            if (upahObj.has("jumlah")) {
                                                labor.setJumlah(upahObj.get("jumlah").getAsDouble());
                                            } else {
                                                labor.setJumlah(labor.getVolume() * labor.getHargaSatuan());
                                            }

                                            workItem.getUpah().add(labor);
                                        }
                                    }

                                    boolean hasJsonTotals = itemObj.has("total_material") || itemObj.has("total_upah") || itemObj.has("total");

                                    double itemTotalMaterial;
                                    double itemTotalUpah;
                                    double itemTotal;

                                    if (hasJsonTotals) {
                                        itemTotalMaterial = jsonTotalMaterial;
                                        itemTotalUpah = jsonTotalUpah;
                                        itemTotal = jsonTotal;
                                    } else {
                                        itemTotalMaterial = 0;
                                        itemTotalUpah = 0;

                                        if (workItem.getMaterial() != null) {
                                            for (WorkDetail.MaterialDetail material : workItem.getMaterial()) {
                                                itemTotalMaterial += material.getJumlah();
                                            }
                                        }

                                        if (workItem.getUpah() != null) {
                                            for (WorkDetail.LaborDetail labor : workItem.getUpah()) {
                                                itemTotalUpah += labor.getJumlah();
                                            }
                                        }
                                        itemTotal = itemTotalMaterial + itemTotalUpah;
                                    }

                                    workItem.setTotalMaterial(itemTotalMaterial);
                                    workItem.setTotalUpah(itemTotalUpah);
                                    workItem.setTotal(itemTotal);

                                    calculatedSubtotalMaterial += itemTotalMaterial;
                                    calculatedSubtotalUpah += itemTotalUpah;
                                    calculatedSubtotal += itemTotal;

                                    category.getItems().add(workItem);
                                } catch (Exception e) {
                                    Log.e(TAG, "  ❌ Error processing item #" + itemIndex + " in category '" + category.getKategori() + "': " + e.getMessage(), e);
                                }
                            }
                        }

                        boolean hasJsonSubtotals = pekerjaanObj.has("subtotal_material") || pekerjaanObj.has("subtotal_upah") || pekerjaanObj.has("subtotal");

                        if (hasJsonSubtotals) {
                            category.setSubtotalMaterial(jsonSubtotalMaterial);
                            category.setSubtotalUpah(jsonSubtotalUpah);
                            category.setSubtotal(jsonSubtotal);
                        } else {
                            category.setSubtotalMaterial(calculatedSubtotalMaterial);
                            category.setSubtotalUpah(calculatedSubtotalUpah);
                            category.setSubtotal(calculatedSubtotal);
                        }

                        workDetail.getPekerjaan().add(category);
                    } catch (Exception e) {
                        Log.e(TAG, "❌ ERROR processing category #" + categoryIndex + ": " + e.getMessage(), e);
                    }
                }
            } else {
                Log.e(TAG, "❌ JSON tidak memiliki field 'pekerjaan'");
            }

            // ========== ringkasan_biaya ==========
            if (jsonObject.has("ringkasan_biaya")) {
                JsonObject ringkasan = jsonObject.getAsJsonObject("ringkasan_biaya");

                double jsonTotalMaterial = ringkasan.has("total_material") ? ringkasan.get("total_material").getAsDouble() : 0;
                double jsonTotalUpah = ringkasan.has("total_upah") ? ringkasan.get("total_upah").getAsDouble() : 0;
                double jsonSubtotalMaterialUpah = ringkasan.has("subtotal_material_upah") ? ringkasan.get("subtotal_material_upah").getAsDouble() : 0;
                double jsonOverheadProfit = ringkasan.has("overhead_profit_10_persen") ? ringkasan.get("overhead_profit_10_persen").getAsDouble() : 0;
                double jsonPpn = ringkasan.has("ppn_11_persen") ? ringkasan.get("ppn_11_persen").getAsDouble() : 0;
                double jsonGrandTotal = ringkasan.has("grand_total") ? ringkasan.get("grand_total").getAsDouble() : 0;
                double jsonBiayaPerMeter = ringkasan.has("biaya_per_meter") ? ringkasan.get("biaya_per_meter").getAsDouble() : 0;
                int jsonPersentaseMaterial = ringkasan.has("persentase_material") ? ringkasan.get("persentase_material").getAsInt() : 0;
                int jsonPersentaseUpah = ringkasan.has("persentase_upah") ? ringkasan.get("persentase_upah").getAsInt() : 0;

                workDetail.setTotalMaterial(jsonTotalMaterial);
                workDetail.setTotalUpah(jsonTotalUpah);
                workDetail.setSubtotalMaterialUpah(jsonSubtotalMaterialUpah);
                workDetail.setOverheadProfit(jsonOverheadProfit);
                workDetail.setPpn(jsonPpn);
                workDetail.setGrandTotal(jsonGrandTotal);
                workDetail.setBiayaPerMeter(jsonBiayaPerMeter);
                workDetail.setPersentaseMaterial(jsonPersentaseMaterial);
                workDetail.setPersentaseUpah(jsonPersentaseUpah);
            }

            return workDetail;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing work detail JSON: " + e.getMessage(), e);
            return null;
        }
    }
}
