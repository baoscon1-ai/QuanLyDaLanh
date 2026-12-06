package com.mycompany.quanlydalanh;

/** Một sản phẩm (tương ứng một dòng trong bảng SanPham). Giá tính bằng đồng. */
public record SanPham(int maSP, String tenSP, String donVi, long giaLe, long giaSi) {
}