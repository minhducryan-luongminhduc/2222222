package com.example.phukilaptop.model;

public class PhuKien {
    private String maPK;
    private String tenPK;
    private String maLoai;
    private String hangTuongThich;
    private double gia;

    public PhuKien(String maPK, String tenPK, String maLoai, String hangTuongThich, double gia) {
        this.maPK = maPK;
        this.tenPK = tenPK;
        this.maLoai = maLoai;
        this.hangTuongThich = hangTuongThich;
        this.gia = gia;
    }

    public String getMaPK() { return maPK; }
    public String getTenPK() { return tenPK; }
    public String getMaLoai() { return maLoai; }
    public String getHangTuongThich() { return hangTuongThich; }
    public double getGia() { return gia; }

    public void setMaPK(String maPK) { this.maPK = maPK; }
    public void setTenPK(String tenPK) { this.tenPK = tenPK; }
    public void setMaLoai(String maLoai) { this.maLoai = maLoai; }
    public void setHangTuongThich(String hangTuongThich) { this.hangTuongThich = hangTuongThich; }
    public void setGia(double gia) { this.gia = gia; }
}

