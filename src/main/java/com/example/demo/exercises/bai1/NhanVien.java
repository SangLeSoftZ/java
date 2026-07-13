package com.example.demo.exercises.bai1;

public abstract class NhanVien {

    protected String ten;
    protected double luongCoBan;

    public NhanVien(String ten, double luongCoBan) {
        this.ten        = ten;
        this.luongCoBan = luongCoBan;
    }

    public abstract double tinhLuong();

    public void inThongTin() {
        System.out.printf("%-20s | Lương: %,.0f VNĐ%n", ten, tinhLuong());
    }
}
