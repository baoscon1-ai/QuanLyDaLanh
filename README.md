# Phần mềm quản lý kinh doanh đá lạnh

Đồ án phần mềm Java - Lớp TH30.08
Sinh viên: Vũ Ngọc Quốc Bảo - MSV: 3025100925

## Giới thiệu
Phần mềm quản lý bán hàng và công nợ cho cơ sở kinh doanh đá lạnh (đá viên to, đá bi),
phục vụ khách lẻ và khách sỉ (quán, tạp hóa), có giao hàng tận nơi.

## Chức năng
- Quản lý khách hàng: thêm, sửa, xóa, tìm kiếm
- Quản lý sản phẩm: thêm, sửa, xóa, tìm kiếm (giá lẻ, giá sỉ)
- Lập hóa đơn: tự chọn giá lẻ hoặc sỉ theo loại khách, giao tận nơi, khách trả trước
- Công nợ: xem hóa đơn còn nợ, thu tiền, xem lịch sử trả tiền

## Công nghệ
Java 21, Java Swing, Maven, SQL Server (JDBC), NetBeans

## Cách chạy
1. Cài SQL Server (bản Express) và SQL Server Management Studio.
2. Mở SSMS, chạy file `database/QuanLyDaLanh.sql` để tạo cơ sở dữ liệu và dữ liệu mẫu.
3. Tạo tài khoản cho phần mềm (chạy trong SSMS):

```sql
USE master;
GO
EXEC xp_instance_regwrite N'HKEY_LOCAL_MACHINE',
  N'Software\Microsoft\MSSQLServer\MSSQLServer', N'LoginMode', REG_DWORD, 2;
GO
CREATE LOGIN dalanh_app WITH PASSWORD = 'Dalanh@2026', CHECK_POLICY = OFF;
GO
USE QuanLyDaLanh;
GO
CREATE USER dalanh_app FOR LOGIN dalanh_app;
ALTER ROLE db_owner ADD MEMBER dalanh_app;
GO
```

4. Mở SQL Server Configuration Manager: bật TCP/IP cho SQLEXPRESS, đặt cổng 1433,
   rồi khởi động lại dịch vụ SQL Server (SQLEXPRESS).
5. Mở project bằng NetBeans (thư mục có file `pom.xml`), chạy file `QuanLyDaLanh.java`.

## Cấu trúc mã nguồn
- `DBConnection`: kết nối SQL Server
- `KhachHang`, `SanPham`, `ChiTietHD`: lớp dữ liệu
- `KhachHangDAO`, `SanPhamDAO`, `HoaDonDAO`, `CongNoDAO`: truy vấn cơ sở dữ liệu (dùng PreparedStatement và transaction)
- `FrmMain`, `FrmKhachHang`, `FrmSanPham`, `FrmHoaDon`, `FrmCongNo`: giao diện
