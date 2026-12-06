package com.mycompany.quanlydalanh;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

/** DAO cho hóa đơn. Phần quan trọng nhất: lưu hóa đơn bằng TRANSACTION. */
public class HoaDonDAO {

    /**
     * Lưu một hóa đơn gồm: 1 dòng HoaDon + nhiều dòng ChiTietHoaDon (+ 1 dòng ThanhToan nếu khách trả tiền).
     * Tất cả nằm trong một transaction: hoặc lưu đủ hết, hoặc có lỗi thì hoàn tác hết.
     *
     * @param maKH null nếu là khách lẻ vãng lai
     * @return mã hóa đơn vừa tạo
     */
    public int luu(Integer maKH, boolean giaoTanNoi, String diaChiGiao, String ghiChu,
            long daTra, List<ChiTietHD> ds) throws SQLException {

        long tongTien = ds.stream().mapToLong(ChiTietHD::thanhTien).sum();

        String sqlHD = "INSERT INTO HoaDon (MaKH, GiaoTanNoi, DiaChiGiao, TongTien, DaTra, GhiChu) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlCT = "INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
        String sqlTT = "INSERT INTO ThanhToan (MaHD, SoTien, GhiChu) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // bắt đầu transaction
            try {
                int maHD;
                try (PreparedStatement ps = conn.prepareStatement(sqlHD, Statement.RETURN_GENERATED_KEYS)) {
                    if (maKH == null) {
                        ps.setNull(1, Types.INTEGER);
                    } else {
                        ps.setInt(1, maKH);
                    }
                    ps.setBoolean(2, giaoTanNoi);
                    ps.setString(3, diaChiGiao);
                    ps.setLong(4, tongTien);
                    ps.setLong(5, daTra);
                    ps.setString(6, ghiChu);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        maHD = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlCT)) {
                    for (ChiTietHD ct : ds) {
                        ps.setInt(1, maHD);
                        ps.setInt(2, ct.maSP());
                        ps.setBigDecimal(3, ct.soLuong());
                        ps.setLong(4, ct.donGia());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                if (daTra > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlTT)) {
                        ps.setInt(1, maHD);
                        ps.setLong(2, daTra);
                        ps.setString(3, daTra >= tongTien ? "Trả đủ" : "Trả trước");
                        ps.executeUpdate();
                    }
                }

                conn.commit(); // mọi thứ ổn: lưu thật
                return maHD;
            } catch (SQLException ex) {
                conn.rollback(); // có lỗi: hoàn tác tất cả
                throw ex;
            }
        }
    }
}