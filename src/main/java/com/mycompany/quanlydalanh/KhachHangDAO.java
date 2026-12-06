package com.mycompany.quanlydalanh;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO = lớp làm việc với bảng KhachHang: lấy, tìm, thêm, sửa, xóa. */
public class KhachHangDAO {

    private KhachHang doc(ResultSet rs) throws SQLException {
        return new KhachHang(
                rs.getInt("MaKH"),
                rs.getString("TenKH"),
                rs.getString("SDT"),
                rs.getString("DiaChi"),
                rs.getString("LoaiKhach"));
    }

    /** Lấy tất cả khách hàng. */
    public List<KhachHang> layTatCa() throws SQLException {
        return timKiem("");
    }

    /** Tìm theo tên hoặc số điện thoại (chuỗi rỗng = lấy tất cả). */
    public List<KhachHang> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT MaKH, TenKH, SDT, DiaChi, LoaiKhach FROM KhachHang "
                + "WHERE TenKH LIKE ? OR SDT LIKE ? ORDER BY MaKH";
        List<KhachHang> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String mau = "%" + tuKhoa + "%";
            ps.setString(1, mau);
            ps.setString(2, mau);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(doc(rs));
                }
            }
        }
        return ds;
    }

    public void them(KhachHang kh) throws SQLException {
        String sql = "INSERT INTO KhachHang (TenKH, SDT, DiaChi, LoaiKhach) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.tenKH());
            ps.setString(2, kh.sdt());
            ps.setString(3, kh.diaChi());
            ps.setString(4, kh.loaiKhach());
            ps.executeUpdate();
        }
    }

    public void sua(KhachHang kh) throws SQLException {
        String sql = "UPDATE KhachHang SET TenKH = ?, SDT = ?, DiaChi = ?, LoaiKhach = ? WHERE MaKH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.tenKH());
            ps.setString(2, kh.sdt());
            ps.setString(3, kh.diaChi());
            ps.setString(4, kh.loaiKhach());
            ps.setInt(5, kh.maKH());
            ps.executeUpdate();
        }
    }

    public void xoa(int maKH) throws SQLException {
        String sql = "DELETE FROM KhachHang WHERE MaKH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKH);
            ps.executeUpdate();
        }
    }
}