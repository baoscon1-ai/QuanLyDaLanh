package com.mycompany.quanlydalanh;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** DAO cho công nợ: xem hóa đơn còn nợ, xem lịch sử trả tiền, thu tiền. */
public class CongNoDAO {

    /** Một hóa đơn còn nợ. */
    public record HoaDonNo(int maHD, String tenKH, LocalDateTime ngayLap,
            long tongTien, long daTra, long conNo) {
    }

    /** Một lần khách trả tiền. */
    public record LanTra(LocalDateTime ngayTra, long soTien, String ghiChu) {
    }

    /** Các hóa đơn còn nợ của khách có tên chứa từ khóa (rỗng = tất cả). */
    public List<HoaDonNo> layHoaDonConNo(String tuKhoa) throws SQLException {
        String sql = "SELECT hd.MaHD, kh.TenKH, hd.NgayLap, hd.TongTien, hd.DaTra, hd.ConNo "
                + "FROM HoaDon hd JOIN KhachHang kh ON kh.MaKH = hd.MaKH "
                + "WHERE hd.ConNo > 0 AND kh.TenKH LIKE ? ORDER BY hd.NgayLap";
        List<HoaDonNo> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new HoaDonNo(
                            rs.getInt("MaHD"),
                            rs.getString("TenKH"),
                            rs.getTimestamp("NgayLap").toLocalDateTime(),
                            rs.getLong("TongTien"),
                            rs.getLong("DaTra"),
                            rs.getLong("ConNo")));
                }
            }
        }
        return ds;
    }

    /** Lịch sử các lần trả tiền của một hóa đơn. */
    public List<LanTra> layLichSu(int maHD) throws SQLException {
        String sql = "SELECT NgayTra, SoTien, GhiChu FROM ThanhToan WHERE MaHD = ? ORDER BY NgayTra, MaTT";
        List<LanTra> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new LanTra(
                            rs.getTimestamp("NgayTra").toLocalDateTime(),
                            rs.getLong("SoTien"),
                            rs.getString("GhiChu")));
                }
            }
        }
        return ds;
    }

    /**
     * Khách trả nợ cho một hóa đơn. Dùng TRANSACTION: ghi lần trả tiền và cộng vào DaTra cùng lúc.
     * Có lỗi giữa chừng thì hoàn tác hết, số liệu không bao giờ bị lệch.
     */
    public void thuTien(int maHD, long soTien, String ghiChu) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long conNo;
                // Khóa dòng hóa đơn để không ai sửa cùng lúc, rồi kiểm tra lại số còn nợ
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT ConNo FROM HoaDon WITH (UPDLOCK) WHERE MaHD = ?")) {
                    ps.setInt(1, maHD);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tìm thấy hóa đơn " + maHD);
                        }
                        conNo = rs.getLong(1);
                    }
                }
                if (soTien > conNo) {
                    throw new SQLException("Số tiền thu lớn hơn số còn nợ (" + conNo + ").");
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE HoaDon SET DaTra = DaTra + ? WHERE MaHD = ?")) {
                    ps.setLong(1, soTien);
                    ps.setInt(2, maHD);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO ThanhToan (MaHD, SoTien, GhiChu) VALUES (?, ?, ?)")) {
                    ps.setInt(1, maHD);
                    ps.setLong(2, soTien);
                    ps.setString(3, ghiChu);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
}