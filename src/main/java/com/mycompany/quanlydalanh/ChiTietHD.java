package com.mycompany.quanlydalanh;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Một dòng trong hóa đơn: bán bao nhiêu của sản phẩm nào, giá bao nhiêu. */
public record ChiTietHD(int maSP, String tenSP, BigDecimal soLuong, long donGia) {

    /** Thành tiền = số lượng x đơn giá, làm tròn đến đồng. */
    public long thanhTien() {
        return soLuong.multiply(BigDecimal.valueOf(donGia)).setScale(0, RoundingMode.HALF_UP).longValue();
    }
}