package com.mycompany.quanlydalanh;

/** Một khách hàng (tương ứng một dòng trong bảng KhachHang). */
public record KhachHang(int maKH, String tenKH, String sdt, String diaChi, String loaiKhach) {
}