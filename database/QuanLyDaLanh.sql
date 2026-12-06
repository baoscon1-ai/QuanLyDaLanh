/* =====================================================
   CSDL: QUẢN LÝ KINH DOANH ĐÁ LẠNH
   Bản chạy lại được nhiều lần (tự xóa DB cũ)
   ===================================================== */
USE master;
GO
IF DB_ID('QuanLyDaLanh') IS NOT NULL
BEGIN
    ALTER DATABASE QuanLyDaLanh SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE QuanLyDaLanh;
END
GO

CREATE DATABASE QuanLyDaLanh;
GO
USE QuanLyDaLanh;
GO

/* ---------- 1. KHÁCH HÀNG ---------- */
CREATE TABLE KhachHang (
    MaKH      INT IDENTITY(1,1) PRIMARY KEY,
    TenKH     NVARCHAR(100) NOT NULL,
    SDT       VARCHAR(15),
    DiaChi    NVARCHAR(200),
    LoaiKhach NVARCHAR(10) NOT NULL DEFAULT N'Lẻ'
              CHECK (LoaiKhach IN (N'Lẻ', N'Sỉ'))
);

/* ---------- 2. SẢN PHẨM ---------- */
CREATE TABLE SanPham (
    MaSP   INT IDENTITY(1,1) PRIMARY KEY,
    TenSP  NVARCHAR(100) NOT NULL,
    DonVi  NVARCHAR(20)  NOT NULL DEFAULT N'bao',
    GiaLe  DECIMAL(12,0) NOT NULL CHECK (GiaLe >= 0),
    GiaSi  DECIMAL(12,0) NOT NULL CHECK (GiaSi >= 0)
);

/* ---------- 3. HÓA ĐƠN ---------- */
CREATE TABLE HoaDon (
    MaHD       INT IDENTITY(1,1) PRIMARY KEY,
    MaKH       INT NULL,
    NgayLap    DATETIME NOT NULL DEFAULT GETDATE(),
    GiaoTanNoi BIT NOT NULL DEFAULT 0,
    DiaChiGiao NVARCHAR(200),
    TongTien   DECIMAL(12,0) NOT NULL DEFAULT 0,
    DaTra      DECIMAL(12,0) NOT NULL DEFAULT 0,
    ConNo AS (TongTien - DaTra),
    GhiChu     NVARCHAR(200),
    CONSTRAINT FK_HoaDon_KhachHang FOREIGN KEY (MaKH) REFERENCES KhachHang(MaKH)
);

/* ---------- 4. CHI TIẾT HÓA ĐƠN ---------- */
CREATE TABLE ChiTietHoaDon (
    MaCT      INT IDENTITY(1,1) PRIMARY KEY,
    MaHD      INT NOT NULL,
    MaSP      INT NOT NULL,
    SoLuong   DECIMAL(10,2) NOT NULL CHECK (SoLuong > 0),
    DonGia    DECIMAL(12,0) NOT NULL,
    ThanhTien AS (CAST(SoLuong * DonGia AS DECIMAL(12,0))),
    CONSTRAINT FK_CT_HoaDon  FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD) ON DELETE CASCADE,
    CONSTRAINT FK_CT_SanPham FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)
);

/* ---------- 5. THANH TOÁN (công nợ) ---------- */
CREATE TABLE ThanhToan (
    MaTT    INT IDENTITY(1,1) PRIMARY KEY,
    MaHD    INT NOT NULL,
    NgayTra DATETIME NOT NULL DEFAULT GETDATE(),
    SoTien  DECIMAL(12,0) NOT NULL CHECK (SoTien > 0),
    GhiChu  NVARCHAR(200),
    CONSTRAINT FK_TT_HoaDon FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD) ON DELETE CASCADE
);

/* ---------- 6. TÀI KHOẢN ---------- */
CREATE TABLE TaiKhoan (
    TenDangNhap NVARCHAR(50) PRIMARY KEY,
    MatKhau     NVARCHAR(255) NOT NULL,
    HoTen       NVARCHAR(100) NOT NULL,
    VaiTro      NVARCHAR(20)  NOT NULL DEFAULT N'NhanVien'
                CHECK (VaiTro IN (N'Admin', N'NhanVien'))
);
GO

/* ---------- DỮ LIỆU MẪU ---------- */
INSERT INTO SanPham (TenSP, DonVi, GiaLe, GiaSi) VALUES
(N'Đá viên to', N'bao', 30000, 25000),
(N'Đá bi',      N'bao', 40000, 30000);

INSERT INTO KhachHang (TenKH, SDT, DiaChi, LoaiKhach) VALUES
(N'Tạp hóa Cô Lan',    '0901000001', N'12 Nguyễn Trãi', N'Sỉ'),
(N'Quán Cà Phê Gió',   '0901000002', N'45 Lê Lợi',      N'Sỉ'),
(N'Tạp hóa Chú Ba',    '0901000003', N'8 Trần Phú',     N'Sỉ'),
(N'Khách lẻ - Anh Nam','0901000004', N'Gần nhà',        N'Lẻ');

INSERT INTO HoaDon (MaKH, NgayLap, GiaoTanNoi, DiaChiGiao, TongTien, DaTra) VALUES
(1, GETDATE(), 1, N'12 Nguyễn Trãi', 300000, 100000),
(2, GETDATE(), 1, N'45 Lê Lợi',      245000, 245000),
(4, GETDATE(), 0, NULL,               30000,  30000);

INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia) VALUES
(1, 2, 10, 30000),
(2, 1, 5,  25000),
(2, 2, 4,  30000),
(3, 1, 1,  30000);

INSERT INTO ThanhToan (MaHD, SoTien, GhiChu) VALUES
(1, 100000, N'Trả trước'),
(2, 245000, N'Trả đủ'),
(3, 30000,  N'Trả đủ');

INSERT INTO TaiKhoan (TenDangNhap, MatKhau, HoTen, VaiTro) VALUES
(N'admin', N'123456', N'Chủ cơ sở', N'Admin');
GO

/* ---------- TRUY VẤN KIỂM TRA ---------- */
SELECT kh.MaKH, kh.TenKH, SUM(hd.ConNo) AS TongNo
FROM KhachHang kh
JOIN HoaDon hd ON hd.MaKH = kh.MaKH
GROUP BY kh.MaKH, kh.TenKH
HAVING SUM(hd.ConNo) > 0;

SELECT CAST(NgayLap AS DATE) AS Ngay, SUM(TongTien) AS DoanhThu
FROM HoaDon
GROUP BY CAST(NgayLap AS DATE);
