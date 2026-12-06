package com.mycompany.quanlydalanh;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Form quản lý sản phẩm: thêm, sửa, xóa, tìm kiếm. */
public class FrmSanPham extends JFrame {

    private final SanPhamDAO dao = new SanPhamDAO();

    private final JTextField txtMa = new JTextField(10);
    private final JTextField txtTen = new JTextField(25);
    private final JTextField txtDonVi = new JTextField(10);
    private final JTextField txtGiaLe = new JTextField(12);
    private final JTextField txtGiaSi = new JTextField(12);
    private final JTextField txtTim = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Mã SP", "Tên sản phẩm", "Đơn vị", "Giá lẻ (đ)", "Giá sỉ (đ)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmSanPham() {
        setTitle("Quản lý sản phẩm");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // đóng form này không tắt cả chương trình
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(taoPanelNhap(), BorderLayout.NORTH);
        add(taoPanelBang(), BorderLayout.CENTER);

        txtMa.setEditable(false);

        pack();
        setSize(850, 480);
        setLocationRelativeTo(null);

        taiDuLieu("");
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelNhap() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        themDong(p, c, 0, "Mã SP:", txtMa, "Đơn vị:", txtDonVi);
        themDong(p, c, 1, "Tên sản phẩm:", txtTen, null, null);
        themDong(p, c, 2, "Giá lẻ (đồng):", txtGiaLe, "Giá sỉ (đồng):", txtGiaSi);

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");
        nut.add(btnThem);
        nut.add(btnSua);
        nut.add(btnXoa);
        nut.add(btnLamMoi);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 4;
        p.add(nut, c);
        return p;
    }

    private void themDong(JPanel p, GridBagConstraints c, int hang,
            String nhan1, java.awt.Component o1, String nhan2, java.awt.Component o2) {
        c.gridy = hang;
        c.gridwidth = 1;
        c.gridx = 0;
        p.add(new JLabel(nhan1), c);
        c.gridx = 1;
        p.add(o1, c);
        if (nhan2 != null) {
            c.gridx = 2;
            p.add(new JLabel(nhan2), c);
            c.gridx = 3;
            p.add(o2, c);
        }
    }

    private JPanel taoPanelBang() {
        JPanel p = new JPanel(new BorderLayout(6, 6));

        JPanel tim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnTatCa = new JButton("Hiện tất cả");
        tim.add(new JLabel("Tìm theo tên sản phẩm:"));
        tim.add(txtTim);
        tim.add(btnTim);
        tim.add(btnTatCa);
        btnTim.addActionListener(e -> taiDuLieu(txtTim.getText().trim()));
        txtTim.addActionListener(e -> taiDuLieu(txtTim.getText().trim()));
        btnTatCa.addActionListener(e -> {
            txtTim.setText("");
            taiDuLieu("");
        });

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                hienThiDongDangChon();
            }
        });

        p.add(tim, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // ---------- Xử lý dữ liệu ----------
    private void taiDuLieu(String tuKhoa) {
        try {
            List<SanPham> ds = dao.timKiem(tuKhoa);
            model.setRowCount(0);
            for (SanPham sp : ds) {
                model.addRow(new Object[]{sp.maSP(), sp.tenSP(), sp.donVi(), sp.giaLe(), sp.giaSi()});
            }
        } catch (SQLException ex) {
            baoLoi("Không tải được dữ liệu", ex);
        }
    }

    private void hienThiDongDangChon() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtMa.setText(String.valueOf(model.getValueAt(row, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(row, 1)));
        txtDonVi.setText(String.valueOf(model.getValueAt(row, 2)));
        txtGiaLe.setText(String.valueOf(model.getValueAt(row, 3)));
        txtGiaSi.setText(String.valueOf(model.getValueAt(row, 4)));
    }

    /** Đọc một số tiền từ ô nhập. Trả về -1 nếu nhập sai. */
    private long docGia(JTextField o) {
        try {
            long v = Long.parseLong(o.getText().trim());
            return v >= 0 ? v : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private boolean hopLe() {
        if (txtTen.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên sản phẩm.");
            txtTen.requestFocus();
            return false;
        }
        if (txtDonVi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đơn vị (ví dụ: bao).");
            txtDonVi.requestFocus();
            return false;
        }
        if (docGia(txtGiaLe) < 0) {
            JOptionPane.showMessageDialog(this, "Giá lẻ phải là số nguyên không âm (ví dụ: 30000).");
            txtGiaLe.requestFocus();
            return false;
        }
        if (docGia(txtGiaSi) < 0) {
            JOptionPane.showMessageDialog(this, "Giá sỉ phải là số nguyên không âm (ví dụ: 25000).");
            txtGiaSi.requestFocus();
            return false;
        }
        return true;
    }

    private SanPham docTuForm(int ma) {
        return new SanPham(ma,
                txtTen.getText().trim(),
                txtDonVi.getText().trim(),
                docGia(txtGiaLe),
                docGia(txtGiaSi));
    }

    private void them() {
        if (!hopLe()) {
            return;
        }
        try {
            dao.them(docTuForm(0));
            taiDuLieu("");
            lamMoi();
            JOptionPane.showMessageDialog(this, "Đã thêm sản phẩm.");
        } catch (SQLException ex) {
            baoLoi("Không thêm được", ex);
        }
    }

    private void sua() {
        if (txtMa.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một sản phẩm trong bảng để sửa.");
            return;
        }
        if (!hopLe()) {
            return;
        }
        try {
            dao.sua(docTuForm(Integer.parseInt(txtMa.getText())));
            taiDuLieu("");
            JOptionPane.showMessageDialog(this, "Đã cập nhật sản phẩm.");
        } catch (SQLException ex) {
            baoLoi("Không sửa được", ex);
        }
    }

    private void xoa() {
        if (txtMa.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một sản phẩm trong bảng để xóa.");
            return;
        }
        int chon = JOptionPane.showConfirmDialog(this,
                "Xóa sản phẩm \"" + txtTen.getText() + "\"?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.xoa(Integer.parseInt(txtMa.getText()));
            taiDuLieu("");
            lamMoi();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547) { // vi phạm khóa ngoại
                JOptionPane.showMessageDialog(this,
                        "Không xóa được vì sản phẩm này đã được bán trong hóa đơn.", "Lỗi",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                baoLoi("Không xóa được", ex);
            }
        }
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtDonVi.setText("bao");
        txtGiaLe.setText("");
        txtGiaSi.setText("");
        table.clearSelection();
        txtTen.requestFocus();
    }

    private void baoLoi(String tieuDe, SQLException ex) {
        JOptionPane.showMessageDialog(this, tieuDe + ":\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}