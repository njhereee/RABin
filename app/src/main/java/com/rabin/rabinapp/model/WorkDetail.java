package com.rabin.rabinapp.model;

import java.util.ArrayList;
import java.util.List;

public class WorkDetail {
    private String tipe;
    private double luasBangunan;
    private String satuanLuas;
    private String deskripsi;
    private int kamarTidur;
    private int kamarMandi;
    private String lokasi;
    private String tahun;
    private String mataUang;
    private List<WorkCategory> pekerjaan;
    private double grandTotal;
    private double totalMaterial;
    private double totalUpah;
    // Ringkasan biaya lengkap
    private double subtotalMaterialUpah;
    private double overheadProfit;
    private double ppn;
    private double biayaPerMeter;
    private int persentaseMaterial;
    private int persentaseUpah;

    public WorkDetail() {
        this.pekerjaan = new ArrayList<>();
    }

    // Getters and Setters
    public String getTipe() {
        return tipe;
    }

    public void setTipe(String tipe) {
        this.tipe = tipe;
    }

    public double getLuasBangunan() {
        return luasBangunan;
    }

    public void setLuasBangunan(double luasBangunan) {
        this.luasBangunan = luasBangunan;
    }

    public String getSatuanLuas() {
        return satuanLuas;
    }

    public void setSatuanLuas(String satuanLuas) {
        this.satuanLuas = satuanLuas;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public int getKamarTidur() {
        return kamarTidur;
    }

    public void setKamarTidur(int kamarTidur) {
        this.kamarTidur = kamarTidur;
    }

    public int getKamarMandi() {
        return kamarMandi;
    }

    public void setKamarMandi(int kamarMandi) {
        this.kamarMandi = kamarMandi;
    }

    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    public String getTahun() {
        return tahun;
    }

    public void setTahun(String tahun) {
        this.tahun = tahun;
    }

    public String getMataUang() {
        return mataUang;
    }

    public void setMataUang(String mataUang) {
        this.mataUang = mataUang;
    }

    public List<WorkCategory> getPekerjaan() {
        return pekerjaan;
    }

    public void setPekerjaan(List<WorkCategory> pekerjaan) {
        this.pekerjaan = pekerjaan;
    }

    public double getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(double grandTotal) {
        this.grandTotal = grandTotal;
    }

    public double getTotalMaterial() {
        return totalMaterial;
    }

    public void setTotalMaterial(double totalMaterial) {
        this.totalMaterial = totalMaterial;
    }

    public double getTotalUpah() {
        return totalUpah;
    }

    public void setTotalUpah(double totalUpah) {
        this.totalUpah = totalUpah;
    }

    public double getSubtotalMaterialUpah() {
        return subtotalMaterialUpah;
    }

    public void setSubtotalMaterialUpah(double subtotalMaterialUpah) {
        this.subtotalMaterialUpah = subtotalMaterialUpah;
    }

    public double getOverheadProfit() {
        return overheadProfit;
    }

    public void setOverheadProfit(double overheadProfit) {
        this.overheadProfit = overheadProfit;
    }

    public double getPpn() {
        return ppn;
    }

    public void setPpn(double ppn) {
        this.ppn = ppn;
    }

    public double getBiayaPerMeter() {
        return biayaPerMeter;
    }

    public void setBiayaPerMeter(double biayaPerMeter) {
        this.biayaPerMeter = biayaPerMeter;
    }

    public int getPersentaseMaterial() {
        return persentaseMaterial;
    }

    public void setPersentaseMaterial(int persentaseMaterial) {
        this.persentaseMaterial = persentaseMaterial;
    }

    public int getPersentaseUpah() {
        return persentaseUpah;
    }

    public void setPersentaseUpah(int persentaseUpah) {
        this.persentaseUpah = persentaseUpah;
    }

    public static class WorkCategory {
        private String kategori;
        private List<WorkItem> items;
        private double subtotalMaterial;
        private double subtotalUpah;
        private double subtotal;

        public WorkCategory() {
            this.items = new ArrayList<>();
        }

        // Getters and Setters
        public String getKategori() {
            return kategori;
        }

        public void setKategori(String kategori) {
            this.kategori = kategori;
        }

        public List<WorkItem> getItems() {
            return items;
        }

        public void setItems(List<WorkItem> items) {
            this.items = items;
        }

        public double getSubtotalMaterial() {
            return subtotalMaterial;
        }

        public void setSubtotalMaterial(double subtotalMaterial) {
            this.subtotalMaterial = subtotalMaterial;
        }

        public double getSubtotalUpah() {
            return subtotalUpah;
        }

        public void setSubtotalUpah(double subtotalUpah) {
            this.subtotalUpah = subtotalUpah;
        }

        public double getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(double subtotal) {
            this.subtotal = subtotal;
        }
    }

    public static class WorkItem {
        private String nama;
        private String satuan;
        private double volume;
        private List<MaterialDetail> material;
        private List<LaborDetail> upah;
        private double totalMaterial;
        private double totalUpah;
        private double total;

        public WorkItem() {
            this.material = new ArrayList<>();
            this.upah = new ArrayList<>();
        }

        // Getters and Setters
        public String getNama() {
            return nama;
        }

        public void setNama(String nama) {
            this.nama = nama;
        }

        public String getSatuan() {
            return satuan;
        }

        public void setSatuan(String satuan) {
            this.satuan = satuan;
        }

        public double getVolume() {
            return volume;
        }

        public void setVolume(double volume) {
            this.volume = volume;
        }

        public List<MaterialDetail> getMaterial() {
            return material;
        }

        public void setMaterial(List<MaterialDetail> material) {
            this.material = material;
        }

        public List<LaborDetail> getUpah() {
            return upah;
        }

        public void setUpah(List<LaborDetail> upah) {
            this.upah = upah;
        }

        public double getTotalMaterial() {
            return totalMaterial;
        }

        public void setTotalMaterial(double totalMaterial) {
            this.totalMaterial = totalMaterial;
        }

        public double getTotalUpah() {
            return totalUpah;
        }

        public void setTotalUpah(double totalUpah) {
            this.totalUpah = totalUpah;
        }

        public double getTotal() {
            return total;
        }

        public void setTotal(double total) {
            this.total = total;
        }
    }

    public static class MaterialDetail {
        private String jenis;
        private double volume;
        private String satuan;
        private double hargaSatuan;
        private double jumlah;

        // Getters and Setters
        public String getJenis() {
            return jenis;
        }

        public void setJenis(String jenis) {
            this.jenis = jenis;
        }

        public double getVolume() {
            return volume;
        }

        public void setVolume(double volume) {
            this.volume = volume;
        }

        public String getSatuan() {
            return satuan;
        }

        public void setSatuan(String satuan) {
            this.satuan = satuan;
        }

        public double getHargaSatuan() {
            return hargaSatuan;
        }

        public void setHargaSatuan(double hargaSatuan) {
            this.hargaSatuan = hargaSatuan;
        }

        public double getJumlah() {
            return jumlah;
        }

        public void setJumlah(double jumlah) {
            this.jumlah = jumlah;
        }
    }

    public static class LaborDetail {
        private String jenis;
        private double volume;
        private String satuan;
        private double hargaSatuan;
        private double jumlah;

        // Getters and Setters
        public String getJenis() {
            return jenis;
        }

        public void setJenis(String jenis) {
            this.jenis = jenis;
        }

        public double getVolume() {
            return volume;
        }

        public void setVolume(double volume) {
            this.volume = volume;
        }

        public String getSatuan() {
            return satuan;
        }

        public void setSatuan(String satuan) {
            this.satuan = satuan;
        }

        public double getHargaSatuan() {
            return hargaSatuan;
        }

        public void setHargaSatuan(double hargaSatuan) {
            this.hargaSatuan = hargaSatuan;
        }

        public double getJumlah() {
            return jumlah;
        }

        public void setJumlah(double jumlah) {
            this.jumlah = jumlah;
        }
    }
}

