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
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Form quản lý khách hàng: thêm, sửa, xóa, tìm kiếm. */
public class FrmKhachHang extends JFrame {

    private final KhachHangDAO dao = new KhachHangDAO();

    private final JTextField txtMa = new JTextField(10);
    private final JTextField txtTen = new JTextField(25);
    private final JTextField txtSdt = new JTextField(15);
    private final JTextField txtDiaChi = new JTextField(25);
    private final JComboBox<String> cboLoai = new JComboBox<>(new String[]{"Lẻ", "Sỉ"});
    private final JTextField txtTim = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Mã KH", "Tên khách hàng", "SĐT", "Địa chỉ", "Loại khách"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // không cho sửa trực tiếp trên bảng
        }
    };
    private final JTable table = new JTable(model);

    public FrmKhachHang() {
        setTitle("Quản lý khách hàng");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(taoPanelNhap(), BorderLayout.NORTH);
        add(taoPanelBang(), BorderLayout.CENTER);

        txtMa.setEditable(false); // mã tự tăng, không cho nhập

        pack();
        setSize(850, 520);
        setLocationRelativeTo(null);

        taiDuLieu("");
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelNhap() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        themDong(p, c, 0, "Mã KH:", txtMa, "Loại khách:", cboLoai);
        themDong(p, c, 1, "Tên khách hàng:", txtTen, "SĐT:", txtSdt);
        themDong(p, c, 2, "Địa chỉ:", txtDiaChi, null, null);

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
        tim.add(new JLabel("Tìm theo tên hoặc SĐT:"));
        tim.add(txtTim);
        tim.add(btnTim);
        tim.add(btnTatCa);
        btnTim.addActionListener(e -> taiDuLieu(txtTim.getText().trim()));
        txtTim.addActionListener(e -> taiDuLieu(txtTim.getText().trim())); // bấm Enter cũng tìm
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
            List<KhachHang> ds = dao.timKiem(tuKhoa);
            model.setRowCount(0);
            for (KhachHang kh : ds) {
                model.addRow(new Object[]{kh.maKH(), kh.tenKH(), kh.sdt(), kh.diaChi(), kh.loaiKhach()});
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
        txtTen.setText(giaTri(row, 1));
        txtSdt.setText(giaTri(row, 2));
        txtDiaChi.setText(giaTri(row, 3));
        cboLoai.setSelectedItem(giaTri(row, 4));
    }

    private String giaTri(int row, int col) {
        Object v = model.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    /** Kiểm tra dữ liệu nhập. Trả về true nếu hợp lệ. */
    private boolean hopLe() {
        if (txtTen.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên khách hàng.");
            txtTen.requestFocus();
            return false;
        }
        String sdt = txtSdt.getText().trim();
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,11}")) {
            JOptionPane.showMessageDialog(this, "Số điện thoại chỉ gồm 9 đến 11 chữ số.");
            txtSdt.requestFocus();
            return false;
        }
        return true;
    }

    private KhachHang docTuForm(int ma) {
        return new KhachHang(ma,
                txtTen.getText().trim(),
                txtSdt.getText().trim(),
                txtDiaChi.getText().trim(),
                (String) cboLoai.getSelectedItem());
    }

    private void them() {
        if (!hopLe()) {
            return;
        }
        try {
            dao.them(docTuForm(0));
            taiDuLieu("");
            lamMoi();
            JOptionPane.showMessageDialog(this, "Đã thêm khách hàng.");
        } catch (SQLException ex) {
            baoLoi("Không thêm được", ex);
        }
    }

    private void sua() {
        if (txtMa.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một khách hàng trong bảng để sửa.");
            return;
        }
        if (!hopLe()) {
            return;
        }
        try {
            dao.sua(docTuForm(Integer.parseInt(txtMa.getText())));
            taiDuLieu("");
            JOptionPane.showMessageDialog(this, "Đã cập nhật khách hàng.");
        } catch (SQLException ex) {
            baoLoi("Không sửa được", ex);
        }
    }

    private void xoa() {
        if (txtMa.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một khách hàng trong bảng để xóa.");
            return;
        }
        int chon = JOptionPane.showConfirmDialog(this,
                "Xóa khách hàng \"" + txtTen.getText() + "\"?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.xoa(Integer.parseInt(txtMa.getText()));
            taiDuLieu("");
            lamMoi();
        } catch (SQLException ex) {
            // Lỗi 547 = vi phạm khóa ngoại: khách đã có hóa đơn nên không xóa được
            if (ex.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(this,
                        "Không xóa được vì khách hàng này đã có hóa đơn.", "Lỗi", JOptionPane.WARNING_MESSAGE);
            } else {
                baoLoi("Không xóa được", ex);
            }
        }
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtSdt.setText("");
        txtDiaChi.setText("");
        cboLoai.setSelectedIndex(0);
        table.clearSelection();
        txtTen.requestFocus();
    }

    private void baoLoi(String tieuDe, SQLException ex) {
        JOptionPane.showMessageDialog(this, tieuDe + ":\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}