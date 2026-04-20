package perpustakaanpro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FormPinjamBuku extends JDialog {

    private Buku buku;
    private String username;
    private PeminjamanDAO peminjamanDAO;

    public FormPinjamBuku(Frame owner, boolean modal, Buku buku, String username) {
        super(owner, modal);
        this.buku = buku;
        this.username = username;
        this.peminjamanDAO = new PeminjamanDAO();

        setTitle("Ajukan Peminjaman Buku — Pinjam.in Library");
        setSize(650, 480);
        setMinimumSize(new Dimension(650, 480));
        setLocationRelativeTo(owner);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Float(0, 0, 650, 480, 20, 20));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_DARK, getWidth(), getHeight(), UITheme.BG_SURFACE);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.dispose();
            }
        };
        root.setOpaque(false);

        root.add(buildTitleBar(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);
        root.add(buildActions(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(16, 12, 40));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.BORDER_SUBTLE);
                g.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 56));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 12));

        MouseAdapter drag = new MouseAdapter() {
            Point start;
            @Override public void mousePressed(MouseEvent e) { start = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - start.x, loc.y + e.getY() - start.y);
            }
        };
        bar.addMouseListener(drag);
        bar.addMouseMotionListener(drag);

        JLabel title = UITheme.createLabel("Formulir Peminjaman Buku", UITheme.FONT_HEADER, UITheme.TEXT_PRIMARY);
        JLabel subtitle = UITheme.createLabel("Ajukan pinjaman dengan jumlah dan perkiraan tanggal kembali", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(title);
        left.add(subtitle);
        bar.add(left, BorderLayout.WEST);

        JButton btnClose = UITheme.createButton("✕", UITheme.BG_FIELD);
        btnClose.setForeground(UITheme.TEXT_SECONDARY);
        btnClose.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnClose.addActionListener(e -> dispose());
        bar.add(btnClose, BorderLayout.EAST);

        return bar;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(25, 0));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));

        // ── LEFT: Book Info Card ──
        JPanel card = UITheme.createCard();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(280, 0));
        card.setBorder(BorderFactory.createEmptyBorder(25, 20, 20, 20));

        // Placeholder cover icon
        JLabel lblCover = new JLabel("📖", SwingConstants.CENTER);
        lblCover.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 70));
        lblCover.setForeground(UITheme.ACCENT_BLUE);
        card.add(lblCover, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JLabel lblJudul = new JLabel("<html><div style='text-align: center;'>" + buku.getJudul() + "</div></html>");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudul.setForeground(UITheme.TEXT_PRIMARY);
        lblJudul.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(lblJudul);

        infoPanel.add(Box.createVerticalStrut(20));
        
        addDetailRow(infoPanel, "Penulis", buku.getPenulis());
        addDetailRow(infoPanel, "Penerbit", buku.getPenerbit() + " (" + buku.getTahunTerbit() + ")");
        addDetailRow(infoPanel, "ISBN", (buku.getIsbn() != null && !buku.getIsbn().isEmpty()) ? buku.getIsbn() : "-");
        
        infoPanel.add(Box.createVerticalGlue());
        
        // Stock badge
        JLabel badgeStok = UITheme.createStatusBadge(buku.getStok() > 0 ? "Stok Tersedia: " + buku.getStok() : "Stok Habis");
        if (buku.getStok() <= 0) badgeStok.setForeground(UITheme.ACCENT_RED);
        badgeStok.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(badgeStok);

        card.add(infoPanel, BorderLayout.CENTER);
        content.add(card, BorderLayout.WEST);

        // ── RIGHT: Form Inputs ──
        JPanel rightForm = new JPanel(new GridBagLayout());
        rightForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 15, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel lblQtyTitle = UITheme.createLabel("Jumlah Buku Dipinjam", UITheme.FONT_LABEL, UITheme.TEXT_MUTED);
        JSpinner spinnerQty = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, buku.getStok()), 1));
        spinnerQty.setFont(new Font("Segoe UI", Font.BOLD, 16));
        spinnerQty.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(8, UITheme.BORDER_SUBTLE), 
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        spinnerQty.setOpaque(true);
        spinnerQty.setBackground(UITheme.BG_FIELD);
        
        rightForm.add(lblQtyTitle, gbc);
        gbc.gridy++;
        rightForm.add(spinnerQty, gbc);

        JLabel lblWarning = new JLabel("Jumlah melebihi stok yang tersedia!");
        lblWarning.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblWarning.setForeground(UITheme.ACCENT_RED);
        lblWarning.setVisible(false);
        
        spinnerQty.addChangeListener(e -> {
            int qty = (Integer) spinnerQty.getValue();
            if (qty > buku.getStok()) {
                lblWarning.setVisible(true);
                spinnerQty.setBackground(new Color(150, 60, 60));
            } else {
                lblWarning.setVisible(false);
                spinnerQty.setBackground(UITheme.BG_FIELD);
            }
        });
        gbc.insets = new Insets(-10, 0, 15, 0);
        gbc.gridy++;
        rightForm.add(lblWarning, gbc);
        gbc.insets = new Insets(0, 0, 15, 0);

        gbc.gridy++;
        JLabel lblTanggal = UITheme.createLabel("Estimasi Tanggal Kembali", UITheme.FONT_LABEL, UITheme.TEXT_MUTED);
        JLabel lblTanggalValue = UITheme.createLabel("📅  " + LocalDate.now().plusDays(14).format(DateTimeFormatter.ofPattern("dd MMM yyyy")), UITheme.FONT_INPUT, UITheme.TEXT_PRIMARY);
        rightForm.add(lblTanggal, gbc);
        gbc.gridy++;
        rightForm.add(lblTanggalValue, gbc);

        gbc.gridy++;
        JLabel lblCatatan = UITheme.createLabel("Catatan Tambahan (Opsional)", UITheme.FONT_LABEL, UITheme.TEXT_MUTED);
        JTextArea txtCatatan = new JTextArea(4, 1);
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        txtCatatan.setFont(UITheme.FONT_INPUT);
        txtCatatan.setForeground(UITheme.TEXT_PRIMARY);
        txtCatatan.setBackground(UITheme.BG_FIELD);
        txtCatatan.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(8, UITheme.BORDER_SUBTLE), 
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        rightForm.add(lblCatatan, gbc);
        gbc.gridy++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        rightForm.add(UITheme.createScrollPane(txtCatatan), gbc);
        
        content.add(rightForm, BorderLayout.CENTER);

        // Store values in component properties for submit action
        content.putClientProperty("spinnerQty", spinnerQty);
        content.putClientProperty("txtCatatan", txtCatatan);

        return content;
    }

    private void addDetailRow(JPanel parent, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(5, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        
        JLabel lbl = UITheme.createLabel(label, UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JLabel val = UITheme.createLabel(value, new Font("Segoe UI", DefaultKeyboardFocusManager.class.getModifiers(), 12), UITheme.TEXT_SECONDARY);
        val.setHorizontalAlignment(SwingConstants.RIGHT);
        
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        parent.add(row);
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new BorderLayout(10, 0));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(0, 22, 18, 22));

        JButton btnSubmit = UITheme.createButton("Kirim Permintaan", UITheme.ACCENT_PURPLE);
        JButton btnCancel = UITheme.createButton("Batal", UITheme.BG_FIELD);
        btnCancel.setForeground(UITheme.TEXT_SECONDARY);

        btnSubmit.addActionListener(e -> submitRequest());
        btnCancel.addActionListener(e -> dispose());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(btnCancel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(btnSubmit);

        actions.add(left, BorderLayout.WEST);
        actions.add(right, BorderLayout.EAST);
        return actions;
    }

    private void submitRequest() {
        JPanel content = (JPanel) getContentPane().getComponent(1);
        JSpinner spinnerQty = (JSpinner) content.getClientProperty("spinnerQty");
        JTextArea txtCatatan = (JTextArea) content.getClientProperty("txtCatatan");

        int qty = (Integer) spinnerQty.getValue();
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah minimal 1 buku.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (qty > buku.getStok()) {
            JOptionPane.showMessageDialog(this, 
                "<html><b>Peringatan - Stok Tidak Cukup!</b><br><br>" +
                "Stok tersedia: <b>" + buku.getStok() + "</b> buku<br>" +
                "Jumlah yang diminta: <b>" + qty + "</b> buku<br><br>" +
                "Silakan kurangi jumlah peminjaman atau pilih buku lain.</html>",
                "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String catatan = txtCatatan.getText().trim();
        peminjamanDAO.ajukanPinjaman(username, buku.getId(), qty);

        String message = "✅ Permintaan peminjaman berhasil dikirim. "
            + "Jumlah buku: " + qty + ". "
            + "Admin akan memverifikasi dalam waktu dekat.";
        JOptionPane.showMessageDialog(this, "<html>" + message + "<br><br>" 
            + "Buku: <b>" + buku.getJudul() + "</b><br>"
            + "Jumlah: <b>" + qty + "</b> buku<br>"
            + (catatan.isEmpty() ? "" : "Catatan: " + catatan) + "</html>",
            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
