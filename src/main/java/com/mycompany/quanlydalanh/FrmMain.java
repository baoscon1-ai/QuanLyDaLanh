package com.mycompany.quanlydalanh;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Màn hình chính: chứa các nút mở từng chức năng. */
public class FrmMain extends JFrame {

    public FrmMain() {
        setTitle("Phần mềm quản lý kinh doanh đá lạnh");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridLayout(0, 1, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel tieuDe = new JLabel("QUẢN LÝ KINH DOANH ĐÁ LẠNH", SwingConstants.CENTER);
        tieuDe.setFont(tieuDe.getFont().deriveFont(java.awt.Font.BOLD, 18f));

        JButton btnKhach = new JButton("Quản lý khách hàng");
        JButton btnSanPham = new JButton("Quản lý sản phẩm");
        JButton btnHoaDon = new JButton("Lập hóa đơn bán hàng");
        JButton btnCongNo = new JButton("Công nợ khách hàng");

        btnKhach.addActionListener(e -> new FrmKhachHang().setVisible(true));
        btnSanPham.addActionListener(e -> new FrmSanPham().setVisible(true));
        btnHoaDon.addActionListener(e -> new FrmHoaDon().setVisible(true));
        btnCongNo.addActionListener(e -> new FrmCongNo().setVisible(true));

        p.add(tieuDe);
        p.add(btnKhach);
        p.add(btnSanPham);
        p.add(btnHoaDon);
        p.add(btnCongNo);

        add(p);
        pack();
        setSize(420, 400);
        setLocationRelativeTo(null);
    }
}