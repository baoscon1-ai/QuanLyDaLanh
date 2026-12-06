package com.mycompany.quanlydalanh;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Form lập hóa đơn bán hàng. Khách sỉ tự áp giá sỉ, khách lẻ áp giá lẻ. */
public class FrmHoaDon extends JFrame {

    private final KhachHangDAO khachDAO = new KhachHangDAO();
    private final SanPhamDAO spDAO = new SanPhamDAO();
    private final HoaDonDAO hdDAO = new HoaDonDAO();

    // Khách lẻ vãng lai: mã 0 nghĩa là không lưu khách vào hóa đơn
    private static final KhachHang VANG_LAI = new KhachHang(0, "Khách lẻ vãng lai (không lưu)", "", "", "Lẻ");

    private final JComboBox<KhachHang> cboKhach = new JComboBox<>();
    private final JCheckBox chkGiao = new JCheckBox("Giao tận nơi");
    private final JTextField txtDiaChiGiao = new JTextField(30);

    private final JComboBox<SanPham> cboSanPham = new JComboBox<>();
    private final JLabel lblDonGia = new JLabel("0");
    private final JTextField txtSoLuong = new JTextField("1", 6);

    private final List<ChiTietHD> gio = new ArrayList<>(); // các dòng trong hóa đơn đang lập
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Sản phẩm", "Số lượng", "Đơn giá (đ)", "Thành tiền (đ)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JLabel lblTong = new JLabel("0");
    private final JTextField txtDaTra = new JTextField("0", 12);
    private final JLabel lblConNo = new JLabel("0");
    private final JTextField txtGhiChu = new JTextField(25);

    private final DecimalFormat dinhDangTien = new DecimalFormat("#,###", daySoVN());

    private static DecimalFormatSymbols daySoVN() {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        return s;
    }

    public FrmHoaDon() {
        setTitle("Lập hóa đơn bán hàng");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(taoPanelKhach(), BorderLayout.NORTH);
        add(taoPanelGiua(), BorderLayout.CENTER);
        add(taoPanelThanhToan(), BorderLayout.SOUTH);

        taiDanhMuc();

        pack();
        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelKhach() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        p.setBorder(BorderFactory.createTitledBorder("Khách hàng"));

        cboKhach.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof KhachHang kh) {
                    setText(kh.maKH() == 0 ? kh.tenKH() : kh.tenKH() + " (" + kh.loaiKhach() + ")");
                }
                return this;
            }
        });
        cboKhach.addActionListener(e -> {
            capNhatDonGia();
            dienDiaChiGiao();
        });

        txtDiaChiGiao.setEnabled(false);
        chkGiao.addActionListener(e -> {
            txtDiaChiGiao.setEnabled(chkGiao.isSelected());
            dienDiaChiGiao();
        });

        p.add(new JLabel("Khách hàng:"));
        p.add(cboKhach);
        p.add(chkGiao);
        p.add(new JLabel("Địa chỉ giao:"));
        p.add(txtDiaChiGiao);
        return p;
    }

    private JPanel taoPanelGiua() {
        JPanel p = new JPanel(new BorderLayout(6, 6));

        JPanel chon = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        chon.setBorder(BorderFactory.createTitledBorder("Chọn sản phẩm"));

        cboSanPham.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof SanPham sp) {
                    setText(sp.tenSP() + " (" + sp.donVi() + ")");
                }
                return this;
            }
        });
        cboSanPham.addActionListener(e -> capNhatDonGia());

        JButton btnThem = new JButton("Thêm vào hóa đơn");
        JButton btnXoaDong = new JButton("Xóa dòng đã chọn");
        btnThem.addActionListener(e -> themVaoGio());
        btnXoaDong.addActionListener(e -> xoaDong());

        chon.add(new JLabel("Sản phẩm:"));
        chon.add(cboSanPham);
        chon.add(new JLabel("Đơn giá áp dụng:"));
        chon.add(lblDonGia);
        chon.add(new JLabel("đ   Số lượng:"));
        chon.add(txtSoLuong);
        chon.add(btnThem);
        chon.add(btnXoaDong);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        p.add(chon, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel taoPanelThanhToan() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Thanh toán"));

        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        lblTong.setFont(lblTong.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        lblConNo.setFont(lblConNo.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        dong1.add(new JLabel("Tổng tiền:"));
        dong1.add(lblTong);
        dong1.add(new JLabel("đ      Khách trả:"));
        dong1.add(txtDaTra);
        dong1.add(new JLabel("đ      Còn nợ:"));
        dong1.add(lblConNo);
        dong1.add(new JLabel("đ"));

        txtDaTra.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                capNhatTien();
            }
        });

        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton btnLuu = new JButton("Lưu hóa đơn");
        JButton btnLamMoi = new JButton("Làm mới");
        btnLuu.addActionListener(e -> luuHoaDon());
        btnLamMoi.addActionListener(e -> lamMoi());
        dong2.add(new JLabel("Ghi chú:"));
        dong2.add(txtGhiChu);
        dong2.add(btnLuu);
        dong2.add(btnLamMoi);

        p.add(dong1, BorderLayout.NORTH);
        p.add(dong2, BorderLayout.SOUTH);
        return p;
    }

    // ---------- Xử lý ----------
    private void taiDanhMuc() {
        try {
            cboKhach.addItem(VANG_LAI);
            for (KhachHang kh : khachDAO.layTatCa()) {
                cboKhach.addItem(kh);
            }
            for (SanPham sp : spDAO.timKiem("")) {
                cboSanPham.addItem(sp);
            }
            capNhatDonGia();
        } catch (SQLException ex) {
            baoLoi("Không tải được danh mục", ex);
        }
    }

    /** Khách sỉ dùng giá sỉ, còn lại dùng giá lẻ. */
    private long layDonGia(KhachHang kh, SanPham sp) {
        return "Sỉ".equals(kh.loaiKhach()) ? sp.giaSi() : sp.giaLe();
    }

    private void capNhatDonGia() {
        KhachHang kh = (KhachHang) cboKhach.getSelectedItem();
        SanPham sp = (SanPham) cboSanPham.getSelectedItem();
        if (kh != null && sp != null) {
            lblDonGia.setText(dinhDangTien.format(layDonGia(kh, sp)));
        }
    }

    private void dienDiaChiGiao() {
        KhachHang kh = (KhachHang) cboKhach.getSelectedItem();
        if (chkGiao.isSelected() && kh != null && kh.maKH() != 0 && kh.diaChi() != null) {
            txtDiaChiGiao.setText(kh.diaChi());
        }
    }

    private void themVaoGio() {
        KhachHang kh = (KhachHang) cboKhach.getSelectedItem();
        SanPham sp = (SanPham) cboSanPham.getSelectedItem();
        if (kh == null || sp == null) {
            return;
        }
        BigDecimal soLuong;
        try {
            soLuong = new BigDecimal(txtSoLuong.getText().trim().replace(',', '.'))
                    .setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            soLuong = BigDecimal.ZERO;
        }
        if (soLuong.signum() <= 0) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số lớn hơn 0 (có thể lẻ, ví dụ 0.5).");
            txtSoLuong.requestFocus();
            return;
        }
        ChiTietHD ct = new ChiTietHD(sp.maSP(), sp.tenSP(), soLuong, layDonGia(kh, sp));
        gio.add(ct);
        model.addRow(new Object[]{ct.tenSP(), ct.soLuong().stripTrailingZeros().toPlainString(),
            dinhDangTien.format(ct.donGia()), dinhDangTien.format(ct.thanhTien())});
        cboKhach.setEnabled(false); // đã có hàng thì khóa ô khách, vì giá phụ thuộc loại khách
        capNhatTien();
    }

    private void xoaDong() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng trong bảng để xóa.");
            return;
        }
        gio.remove(row);
        model.removeRow(row);
        if (gio.isEmpty()) {
            cboKhach.setEnabled(true);
        }
        capNhatTien();
    }

    private long tongTien() {
        return gio.stream().mapToLong(ChiTietHD::thanhTien).sum();
    }

    /** Đọc số tiền khách trả. Trả về -1 nếu nhập sai. */
    private long docDaTra() {
        try {
            long v = Long.parseLong(txtDaTra.getText().trim().replace(".", ""));
            return v >= 0 ? v : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void capNhatTien() {
        long tong = tongTien();
        lblTong.setText(dinhDangTien.format(tong));
        long daTra = docDaTra();
        lblConNo.setText(daTra < 0 ? "?" : dinhDangTien.format(tong - daTra));
    }

    private void luuHoaDon() {
        if (gio.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hóa đơn chưa có sản phẩm nào.");
            return;
        }
        long tong = tongTien();
        long daTra = docDaTra();
        if (daTra < 0) {
            JOptionPane.showMessageDialog(this, "Số tiền khách trả phải là số nguyên không âm.");
            txtDaTra.requestFocus();
            return;
        }
        if (daTra > tong) {
            JOptionPane.showMessageDialog(this, "Số tiền khách trả không được lớn hơn tổng tiền.");
            return;
        }
        KhachHang kh = (KhachHang) cboKhach.getSelectedItem();
        if (kh.maKH() == 0 && daTra < tong) {
            JOptionPane.showMessageDialog(this,
                    "Khách lẻ vãng lai phải trả đủ tiền.\nNếu cho nợ, hãy chọn khách trong danh sách.");
            return;
        }
        String diaChiGiao = null;
        if (chkGiao.isSelected()) {
            diaChiGiao = txtDiaChiGiao.getText().trim();
            if (diaChiGiao.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập địa chỉ giao hàng.");
                txtDiaChiGiao.requestFocus();
                return;
            }
        }
        try {
            int maHD = hdDAO.luu(kh.maKH() == 0 ? null : kh.maKH(), chkGiao.isSelected(), diaChiGiao,
                    txtGhiChu.getText().trim(), daTra, new ArrayList<>(gio));
            JOptionPane.showMessageDialog(this, "Đã lưu hóa đơn số " + maHD
                    + ".\nTổng tiền: " + dinhDangTien.format(tong) + " đ"
                    + "\nCòn nợ: " + dinhDangTien.format(tong - daTra) + " đ");
            lamMoi();
        } catch (SQLException ex) {
            baoLoi("Không lưu được hóa đơn", ex);
        }
    }

    private void lamMoi() {
        gio.clear();
        model.setRowCount(0);
        cboKhach.setEnabled(true);
        cboKhach.setSelectedIndex(0);
        chkGiao.setSelected(false);
        txtDiaChiGiao.setText("");
        txtDiaChiGiao.setEnabled(false);
        txtSoLuong.setText("1");
        txtDaTra.setText("0");
        txtGhiChu.setText("");
        capNhatTien();
        capNhatDonGia();
    }

    private void baoLoi(String tieuDe, SQLException ex) {
        JOptionPane.showMessageDialog(this, tieuDe + ":\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}