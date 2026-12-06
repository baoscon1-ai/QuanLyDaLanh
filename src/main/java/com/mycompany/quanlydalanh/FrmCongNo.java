package com.mycompany.quanlydalanh;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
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

/** Form công nợ: xem hóa đơn còn nợ của khách và ghi nhận khi khách trả tiền. */
public class FrmCongNo extends JFrame {

    private final CongNoDAO dao = new CongNoDAO();
    private List<CongNoDAO.HoaDonNo> dsNo = List.of(); // danh sách đang hiển thị trong bảng trên

    private final JTextField txtTim = new JTextField(20);
    private final JLabel lblTongNo = new JLabel("0");

    private final DefaultTableModel modelNo = new DefaultTableModel(
            new Object[]{"Mã HĐ", "Khách hàng", "Ngày lập", "Tổng tiền (đ)", "Đã trả (đ)", "Còn nợ (đ)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tableNo = new JTable(modelNo);

    private final DefaultTableModel modelLS = new DefaultTableModel(
            new Object[]{"Ngày trả", "Số tiền (đ)", "Ghi chú"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tableLS = new JTable(modelLS);

    private final JLabel lblDangChon = new JLabel("Chưa chọn hóa đơn nào.");
    private final JTextField txtSoTien = new JTextField(12);
    private final JTextField txtGhiChu = new JTextField(20);

    private final DecimalFormat dinhDangTien = new DecimalFormat("#,###", daySoVN());
    private final DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static DecimalFormatSymbols daySoVN() {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        return s;
    }

    public FrmCongNo() {
        setTitle("Công nợ khách hàng");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(taoPanelTim(), BorderLayout.NORTH);
        add(taoPanelBang(), BorderLayout.CENTER);
        add(taoPanelThuTien(), BorderLayout.SOUTH);

        pack();
        setSize(900, 640);
        setLocationRelativeTo(null);

        taiDuLieu();
    }

    // ---------- Dựng giao diện ----------
    private JPanel taoPanelTim() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnTatCa = new JButton("Hiện tất cả");
        btnTim.addActionListener(e -> taiDuLieu());
        txtTim.addActionListener(e -> taiDuLieu());
        btnTatCa.addActionListener(e -> {
            txtTim.setText("");
            taiDuLieu();
        });
        lblTongNo.setFont(lblTongNo.getFont().deriveFont(java.awt.Font.BOLD, 16f));

        p.add(new JLabel("Tìm theo tên khách:"));
        p.add(txtTim);
        p.add(btnTim);
        p.add(btnTatCa);
        p.add(new JLabel("      Tổng nợ đang hiển thị:"));
        p.add(lblTongNo);
        p.add(new JLabel("đ"));
        return p;
    }

    private JPanel taoPanelBang() {
        JPanel p = new JPanel(new GridLayout(2, 1, 8, 8));

        tableNo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableNo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                hienThiHoaDonDangChon();
            }
        });
        JScrollPane sp1 = new JScrollPane(tableNo);
        sp1.setBorder(BorderFactory.createTitledBorder("Hóa đơn còn nợ"));

        JScrollPane sp2 = new JScrollPane(tableLS);
        sp2.setBorder(BorderFactory.createTitledBorder("Lịch sử trả tiền của hóa đơn đã chọn"));

        p.add(sp1);
        p.add(sp2);
        return p;
    }

    private JPanel taoPanelThuTien() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Thu tiền"));

        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton btnThu = new JButton("Thu tiền");
        JButton btnThuHet = new JButton("Thu hết số nợ");
        btnThu.addActionListener(e -> thuTien());
        btnThuHet.addActionListener(e -> {
            int row = tableNo.getSelectedRow();
            if (row >= 0) {
                txtSoTien.setText(String.valueOf(dsNo.get(row).conNo()));
            }
        });
        dong2.add(new JLabel("Số tiền thu (đ):"));
        dong2.add(txtSoTien);
        dong2.add(btnThuHet);
        dong2.add(new JLabel("Ghi chú:"));
        dong2.add(txtGhiChu);
        dong2.add(btnThu);

        p.add(lblDangChon, BorderLayout.NORTH);
        p.add(dong2, BorderLayout.SOUTH);
        return p;
    }

    // ---------- Xử lý ----------
    private void taiDuLieu() {
        try {
            dsNo = dao.layHoaDonConNo(txtTim.getText().trim());
            modelNo.setRowCount(0);
            modelLS.setRowCount(0);
            long tong = 0;
            for (CongNoDAO.HoaDonNo h : dsNo) {
                modelNo.addRow(new Object[]{h.maHD(), h.tenKH(), h.ngayLap().format(dinhDangNgay),
                    dinhDangTien.format(h.tongTien()), dinhDangTien.format(h.daTra()),
                    dinhDangTien.format(h.conNo())});
                tong += h.conNo();
            }
            lblTongNo.setText(dinhDangTien.format(tong));
            lblDangChon.setText("Chưa chọn hóa đơn nào.");
            txtSoTien.setText("");
        } catch (SQLException ex) {
            baoLoi("Không tải được dữ liệu", ex);
        }
    }

    private void hienThiHoaDonDangChon() {
        int row = tableNo.getSelectedRow();
        if (row < 0) {
            return;
        }
        CongNoDAO.HoaDonNo h = dsNo.get(row);
        lblDangChon.setText("Hóa đơn số " + h.maHD() + " - " + h.tenKH()
                + " - còn nợ " + dinhDangTien.format(h.conNo()) + " đ");
        try {
            modelLS.setRowCount(0);
            for (CongNoDAO.LanTra l : dao.layLichSu(h.maHD())) {
                modelLS.addRow(new Object[]{l.ngayTra().format(dinhDangNgay),
                    dinhDangTien.format(l.soTien()), l.ghiChu()});
            }
        } catch (SQLException ex) {
            baoLoi("Không tải được lịch sử trả tiền", ex);
        }
    }

    private void thuTien() {
        int row = tableNo.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một hóa đơn còn nợ trong bảng.");
            return;
        }
        CongNoDAO.HoaDonNo h = dsNo.get(row);
        long soTien;
        try {
            soTien = Long.parseLong(txtSoTien.getText().trim().replace(".", ""));
        } catch (NumberFormatException ex) {
            soTien = 0;
        }
        if (soTien <= 0) {
            JOptionPane.showMessageDialog(this, "Số tiền thu phải là số nguyên lớn hơn 0.");
            txtSoTien.requestFocus();
            return;
        }
        if (soTien > h.conNo()) {
            JOptionPane.showMessageDialog(this, "Số tiền thu không được lớn hơn số còn nợ ("
                    + dinhDangTien.format(h.conNo()) + " đ).");
            return;
        }
        String ghiChu = txtGhiChu.getText().trim();
        try {
            dao.thuTien(h.maHD(), soTien, ghiChu.isEmpty() ? "Trả nợ" : ghiChu);
            JOptionPane.showMessageDialog(this, "Đã thu " + dinhDangTien.format(soTien)
                    + " đ cho hóa đơn số " + h.maHD() + ".\nCòn nợ: "
                    + dinhDangTien.format(h.conNo() - soTien) + " đ");
            txtGhiChu.setText("");
            taiDuLieu();
        } catch (SQLException ex) {
            baoLoi("Không thu được tiền", ex);
        }
    }

    private void baoLoi(String tieuDe, SQLException ex) {
        JOptionPane.showMessageDialog(this, tieuDe + ":\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}