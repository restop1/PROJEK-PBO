package perpustakaanpro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * FormTambahBuku - Dialog modern untuk tambah / edit buku.
 * Menggunakan card layout elegan dengan field animasi.
 */
public class FormTambahBuku extends JDialog {

    private JPanel root;
    private JTextField txtJudul, txtPenulis, txtPenerbit, txtTahun, txtISBN, txtStok, txtHarga;
    private JButton btnSimpan, btnBatal, btnScanISBN;
    private Buku bukuToEdit;
    private BukuDAO bukuDAO;

    public FormTambahBuku(Frame owner, boolean modal, Buku buku) {
        super(owner, modal);
        this.bukuToEdit = buku;
        this.bukuDAO = new BukuDAO();

        boolean isEdit = buku != null;
        setTitle(isEdit ? "Edit Buku — Pinjam.in Library" : "Tambah Buku — Pinjam.in Library");
        setSize(520, 600);
        setMinimumSize(new Dimension(460, 540));
        setLocationRelativeTo(owner);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Float(0, 0, 520, 600, 20, 20));

        // Root panel
        root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(8, 8, 25), getWidth(), getHeight(), new Color(15, 15, 45));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                // Border
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.dispose();
            }
        };
        root.setOpaque(false);

        // ── Title Bar ──────────────────────────────────────────────
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.setPreferredSize(new Dimension(0, 56));
        titleBar.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 12));

        // Drag
        MouseAdapter drag = new MouseAdapter() {
            Point start;
            @Override public void mousePressed(MouseEvent e) { start = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - start.x, loc.y + e.getY() - start.y);
            }
        };
        titleBar.addMouseListener(drag);
        titleBar.addMouseMotionListener(drag);

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        titleLeft.setOpaque(false);
        JLabel ico = new JLabel(isEdit ? "✎" : "➕");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        ico.setForeground(isEdit ? UITheme.ACCENT_YELLOW : UITheme.ACCENT_GREEN);
        JLabel t = new JLabel(isEdit ? "Edit Data Buku" : "Tambah Buku Baru");
        t.setFont(new Font("Segoe UI", Font.BOLD, 16));
        t.setForeground(UITheme.TEXT_PRIMARY);
        titleLeft.add(ico); titleLeft.add(t);
        titleBar.add(titleLeft, BorderLayout.WEST);

        JButton btnClose = new JButton("✕");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClose.setForeground(UITheme.TEXT_MUTED);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btnClose.setForeground(UITheme.ACCENT_RED); }
            @Override public void mouseExited(MouseEvent e) { btnClose.setForeground(UITheme.TEXT_MUTED); }
        });
        btnClose.addActionListener(e -> dispose());
        titleBar.add(btnClose, BorderLayout.EAST);


        root.add(titleBar, BorderLayout.NORTH);

        // ── Form Content ────────────────────────────────────────────
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 28, 16, 28));

        // Row helper
        txtJudul   = addFormRow(formPanel, "Judul Buku", "Masukkan judul buku");
        txtPenulis = addFormRow(formPanel, "Penulis", "Nama penulis buku");
        txtPenerbit= addFormRow(formPanel, "Penerbit", "Nama penerbit");
        txtTahun   = addFormRow(formPanel, "Tahun Terbit", "Contoh: 2023");
        txtISBN    = addFormRow(formPanel, "ISBN", "Nomor ISBN buku");
        txtStok    = addFormRow(formPanel, "Stok", "Jumlah stok tersedia");
        txtHarga   = addFormRow(formPanel, "Harga (Rp)", "Harga buku");

        // Pre-fill jika edit
        if (isEdit) {
            txtJudul.setText(buku.getJudul());
            txtPenulis.setText(buku.getPenulis());
            txtPenerbit.setText(buku.getPenerbit());
            txtTahun.setText(String.valueOf(buku.getTahunTerbit()));
            txtISBN.setText(buku.getIsbn());
            txtStok.setText(String.valueOf(buku.getStok()));
            double h = buku.getHarga();
            if(h == (long) h) {
                txtHarga.setText(String.format("%,d", (long)h).replace(',', '.'));
            } else {
                txtHarga.setText(String.valueOf(h));
            }
        }

        JScrollPane sp = new JScrollPane(formPanel);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        UITheme.styleScrollBar(sp.getVerticalScrollBar());
        root.add(sp, BorderLayout.CENTER);

        // ── Action Bar ──────────────────────────────────────────────
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BG_CARD);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.BORDER_SUBTLE);
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        actionBar.setOpaque(false);

        btnBatal = UITheme.createButton("✕ Batal", UITheme.BG_FIELD);
        btnBatal.setForeground(UITheme.TEXT_SECONDARY);
        btnScanISBN = UITheme.createButton("📱 Scan ISBN", UITheme.ACCENT_BLUE);
        btnSimpan = UITheme.createButton(isEdit ? "✓ Simpan Perubahan" : "✓ Tambahkan Buku", 
            isEdit ? UITheme.ACCENT_YELLOW : UITheme.ACCENT_GREEN);

        btnScanISBN.addActionListener(e -> scanISBNFromPhone());
        actionBar.add(btnScanISBN);
        actionBar.add(btnBatal);
        actionBar.add(btnSimpan);
        root.add(actionBar, BorderLayout.SOUTH);

        btnSimpan.addActionListener(this::simpanAction);
        btnBatal.addActionListener(e -> dispose());

        setContentPane(root);
    }

    @Override
    public void setVisible(boolean b) {
        super.setVisible(b);
        if (b) {
            UITheme.fadeIn(root, 300);
        }
    }

    private void scanISBNFromPhone() {
        String qrText = JOptionPane.showInputDialog(this,
            "Scan QR buku dengan handphone, lalu tempel hasil scan di sini:\n" +
            "Contoh: 9781234567897 atau ISBN 9781234567897",
            "Scan QR ISBN", JOptionPane.QUESTION_MESSAGE);
        if (qrText == null) {
            return;
        }

        String isbn = extractISBN(qrText);
        if (isbn == null) {
            JOptionPane.showMessageDialog(this,
                "Teks QR tidak berisi ISBN yang valid. Pastikan hasil scan QR adalah nomor ISBN buku.",
                "Scan Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        txtISBN.setText(isbn);
        JOptionPane.showMessageDialog(this,
            "ISBN berhasil diisi otomatis:\n" + isbn,
            "Scan Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private String extractISBN(String rawText) {
        if (rawText == null) {
            return null;
        }
        String sanitized = rawText.trim()
            .replaceAll("(?i)ISBN(?:-1[03])?[:\\s]*", "")
            .replaceAll("[^0-9Xx]", "");

        if (sanitized.matches("\\d{13}")) {
            return sanitized;
        }
        if (sanitized.matches("\\d{9}[0-9Xx]")) {
            return sanitized.toUpperCase();
        }
        return null;
    }

    /** Helper: tambahkan baris label + field. */
    private JTextField addFormRow(JPanel parent, String label, String placeholder) {
        JLabel lbl = UITheme.createLabel(label.toUpperCase(), UITheme.FONT_LABEL, UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createRigidArea(new Dimension(0, 5)));

        JTextField field = UITheme.createTextField();
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        // Placeholder hint via tool tip
        field.setToolTipText(placeholder);
        parent.add(field);
        parent.add(Box.createRigidArea(new Dimension(0, 14)));

        return field;
    }

    private void simpanAction(java.awt.event.ActionEvent e) {
        try {
            if (txtJudul.getText().isBlank()) {
                shake(txtJudul, "Judul tidak boleh kosong!");
                return;
            }
            Buku b = new Buku();
            b.setJudul(txtJudul.getText().trim());
            b.setPenulis(txtPenulis.getText().trim());
            b.setPenerbit(txtPenerbit.getText().trim());
            b.setTahunTerbit(Integer.parseInt(txtTahun.getText().trim()));
            b.setIsbn(txtISBN.getText().trim());
            b.setStok(Integer.parseInt(txtStok.getText().trim()));
            String hargaClean = txtHarga.getText().trim().replace(".", "");
            // jika pengguna menggunakan koma sebagai desimal, ganti ke titik
            // jika terlanjur ada titik desimal dari db, abaikan
            if(hargaClean.contains(",") && !hargaClean.contains(".")) {
                hargaClean = hargaClean.replace(",", ".");
            }
            b.setHarga(Double.parseDouble(hargaClean));

            if (bukuToEdit == null) {
                bukuDAO.tambahBuku(b);
                // Generate QR Code untuk buku baru
                String qrPath = bukuDAO.generateQRCode(b.getId());
                if (qrPath != null) {
                    JOptionPane.showMessageDialog(this, "✅  Buku berhasil ditambahkan!\nQR Code: " + qrPath, "Sukses", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "✅  Buku berhasil ditambahkan!\n(Warning: QR Code gagal generate)", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                b.setId(bukuToEdit.getId());
                bukuDAO.updateBuku(b);
                JOptionPane.showMessageDialog(this, "✅  Buku berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "⚠  Pastikan Tahun, Stok, dan Harga berupa angka!", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "✕  Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void shake(JComponent comp, String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
        Point origin = comp.getLocation();
        Timer t = new Timer(30, null);
        int[] count = {0};
        int[] dx = {-5, 5, -4, 4, -2, 2, 0};
        t.addActionListener(e -> {
            if (count[0] >= dx.length) { t.stop(); comp.setLocation(origin); return; }
            comp.setLocation(origin.x + dx[count[0]++], origin.y);
        });
        t.start();
    }
}
