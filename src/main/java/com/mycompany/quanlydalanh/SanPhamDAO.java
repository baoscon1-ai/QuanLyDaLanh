package com.mycompany.quanlydalanh;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO cho bảng SanPham: lấy, tìm, thêm, sửa, xóa. */
public class SanPhamDAO {

    private SanPham doc(ResultSet rs) throws SQLException {
        return new SanPham(
                rs.getInt("MaSP"),
                rs.getString("TenSP"),
                rs.getString("DonVi"),
                rs.getLong("GiaLe"),
                rs.getLong("GiaSi"));
    }

    /** Tìm theo tên sản phẩm (chuỗi rỗng = lấy tất cả). */
    public List<SanPham> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT MaSP, TenSP, DonVi, GiaLe, GiaSi FROM SanPham "
                + "WHERE TenSP LIKE ? ORDER BY MaSP";
        List<SanPham> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }
        }
        return ds;
    }

    public void them(SanPham sp) throws SQLException {
        String sql = "INSERT INTO SanPham (TenSP, DonVi, GiaLe, GiaSi) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.tenSP());
            ps.setString(2, sp.donVi());
            ps.setLong(3, sp.giaLe());
            ps.setLong(4, sp.giaSi());
            ps.executeUpdate();
        }
    }

    public void sua(SanPham sp) throws SQLException {
        String sql = "UPDATE SanPham SET TenSP = ?, DonVi = ?, GiaLe = ?, GiaSi = ? WHERE MaSP = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.tenSP());
            ps.setString(2, sp.donVi());
            ps.setLong(3, sp.giaLe());
            ps.setLong(4, sp.giaSi());
            ps.setInt(5, sp.maSP());
            ps.executeUpdate();
        }
    }

    public void xoa(int maSP) throws SQLException {
        String sql = "DELETE FROM SanPham WHERE MaSP = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSP);
            ps.executeUpdate();
        }
    }
}