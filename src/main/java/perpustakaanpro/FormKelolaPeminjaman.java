package perpustakaanpro;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * FormKelolaPeminjaman - Dialog modern manajemen & riwayat peminjaman buku.
 */
public class FormKelolaPeminjaman extends JPanel {

    private String role, username;
    private PeminjamanDAO peminjamanDAO;
    private BukuDAO bukuDAO;
    private JTable tablePeminjaman;
    private DefaultTableModel tableModel;

    public FormKelolaPeminjaman(String role, String username) {
        this.role = role;
        this.username = username;
        this.peminjamanDAO = new PeminjamanDAO();
        this.bukuDAO = new BukuDAO();

        boolean isAdmin = "admin".equalsIgnoreCase(role);

        setLayout(new BorderLayout());
        setOpaque(false);

        // Root
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        root.setOpaque(false);

        // ── Title Bar ──────────────────────────────────────────────
        JPanel titleBar = buildTitleBar(isAdmin);
        root.add(titleBar, BorderLayout.NORTH);

        // ── Content ────────────────────────────────────────────────
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Status Filter (admin only)
        if (isAdmin) {
            JPanel filterRow = buildFilterRow();
            content.add(filterRow, BorderLayout.NORTH);
        }

        // Table
        content.add(buildTablePanel(), BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);

        // ── Action Bar ──────────────────────────────────────────────
        root.add(buildActionBar(isAdmin), BorderLayout.SOUTH);

        add(root, BorderLayout.CENTER);
        loadData(null);
    }

    private JPanel buildTitleBar(boolean isAdmin) {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(20, 15, 50),
                    getWidth(), getHeight(), new Color(30, 22, 65));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 75));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        left.setOpaque(false);
        JLabel ico = new JLabel(isAdmin ? "📋" : "📖");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        JLabel t = new JLabel(isAdmin ? "Kelola Peminjaman Buku" : "Riwayat Peminjaman Saya");
        t.setFont(UITheme.FONT_HEADER);
        t.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("  |  " + (isAdmin ? "Panel Admin" : "User: " + username));
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        left.add(ico); left.add(t); left.add(sub);
        bar.add(left, BorderLayout.WEST);

        return bar;
    }

    private JPanel buildFilterRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        JLabel lbl = UITheme.createLabel("Filter Status:", UITheme.FONT_LABEL, UITheme.TEXT_SECONDARY);
        row.add(lbl);

        String[] filters = {"Semua", "Menunggu", "Dipinjam", "Dikembalikan", "Ditolak"};
        ButtonGroup group = new ButtonGroup();
        for (String filter : filters) {
            JToggleButton btn = new JToggleButton(filter);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btn.setForeground(UITheme.TEXT_SECONDARY);
            btn.setBackground(UITheme.BG_FIELD);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createCompoundBorder(
                new UITheme.RoundedBorder(6, UITheme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
            ));
            btn.setOpaque(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (filter.equals("Semua")) {
                btn.setSelected(true);
                btn.setBackground(UITheme.ACCENT_PURPLE);
                btn.setForeground(Color.WHITE);
            }
            btn.addActionListener(e -> {
                String f = filter.equals("Semua") ? null : filter;
                loadData(f);
                
                // Clear colors for all buttons in group
                java.util.Enumeration<AbstractButton> elements = group.getElements();
                while (elements.hasMoreElements()) {
                    AbstractButton toggleBtn = elements.nextElement();
                    toggleBtn.setBackground(UITheme.BG_FIELD);
                    toggleBtn.setForeground(UITheme.TEXT_SECONDARY);
                }
                
                // Update selected style
                btn.setBackground(UITheme.ACCENT_PURPLE);
                btn.setForeground(Color.WHITE);
            });
            group.add(btn);
            row.add(btn);
        }
        return row;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Username", "Buku ID", "Judul Buku", "Jumlah", "Tgl Pinjam", "Tgl Kembali", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablePeminjaman = new JTable(tableModel);
        UITheme.styleTable(tablePeminjaman);

        // Custom renderer untuk status kolom
        tablePeminjaman.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (isSelected) {
                    setBackground(new Color(99, 179, 237, 55));
                    setForeground(UITheme.TEXT_PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? UITheme.BG_SURFACE : UITheme.BG_CARD);
                    setForeground(UITheme.TEXT_SECONDARY);
                }
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(LEFT);

                // Kolom Status (index 7)
                if (col == 7 && value != null) {
                    String status = value.toString().toLowerCase();
                    switch (status) {
                        case "menunggu":     setForeground(UITheme.ACCENT_YELLOW); break;
                        case "dipinjam":     setForeground(UITheme.ACCENT_BLUE); break;
                        case "dikembalikan": setForeground(UITheme.ACCENT_TEAL); break;
                        case "ditolak":      setForeground(UITheme.ACCENT_RED); break;
                        default:             setForeground(UITheme.TEXT_SECONDARY); break;
                    }
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                }
                return this;
            }
        });

        int[] widths = {40, 100, 60, 200, 50, 110, 110, 100};
        for (int i = 0; i < widths.length; i++) {
            tablePeminjaman.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        panel.add(UITheme.createScrollPane(tablePeminjaman), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildActionBar(boolean isAdmin) {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BG_CARD);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.BORDER_SUBTLE);
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 58));
        bar.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        if (isAdmin) {
            JButton btnScanQR = UITheme.createButton("📱 Scan QR", UITheme.ACCENT_BLUE);
            JButton btnKembali = UITheme.createButton("↩ Tandai Dikembalikan", UITheme.ACCENT_TEAL);
            JButton btnRefresh = UITheme.createButton("↺ Refresh", UITheme.BG_FIELD);
            btnRefresh.setForeground(UITheme.TEXT_SECONDARY);

            btnScanQR.addActionListener(e -> scanQRCode());
            btnKembali.addActionListener(e -> updateStatus("Dikembalikan"));
            btnRefresh.addActionListener(e -> loadData(null));

            left.add(btnScanQR); left.add(btnKembali); left.add(btnRefresh);
        }

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void loadData(String filterStatus) {
        tableModel.setRowCount(0);
        String fetchUser = "admin".equalsIgnoreCase(role) ? null : username;
        List<Peminjaman> list = peminjamanDAO.getRiwayat(fetchUser);
        for (Peminjaman p : list) {
            String status = p.getStatus() != null ? p.getStatus() : "";
            if (filterStatus == null || filterStatus.equalsIgnoreCase(status)) {
                tableModel.addRow(new Object[]{
                    p.getId(), p.getUsername(), p.getBukuId(), p.getJudulBuku(),
                    p.getJumlah(), p.getTanggalPinjam(), p.getTanggalKembali(), status
                });
            }
        }
    }

    private void updateStatus(String newStatus) {
        int row = tablePeminjaman.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data peminjaman di tabel terlebih dahulu!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        
        // Jika mengembalikan buku, tambah stok
        boolean success = true;
        if (newStatus.equals("Dikembalikan")) {
            int bukuId = peminjamanDAO.getBukuIdFromPeminjaman(id);
            if (bukuId != -1) {
                success = bukuDAO.tambahStok(bukuId);
                if (!success) {
                    JOptionPane.showMessageDialog(this, "Error: Gagal menambah stok buku!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        }
        
        peminjamanDAO.updateStatus(id, newStatus);
        loadData(null);
        JOptionPane.showMessageDialog(this,
            "✅  Status berhasil diperbarui menjadi: " + newStatus,
            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void scanQRCode() {
        String qrCode = JOptionPane.showInputDialog(this, "Masukkan kode QR buku:", "Scan QR Code", JOptionPane.QUESTION_MESSAGE);
        if (qrCode != null && !qrCode.trim().isEmpty()) {
            Buku buku = bukuDAO.getBukuByQR(qrCode.trim());
            if (buku != null) {
                // Lakukan peminjaman atau pengembalian berdasarkan status
                int option = JOptionPane.showOptionDialog(this,
                    "Buku: " + buku.getJudul() + "\nStatus: " + buku.getStatus() + "\n\nPilih aksi:",
                    "QR Code Detected",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{"Pinjam", "Kembalikan"},
                    "Pinjam");
                
                if (option == 0) { // Pinjam
                    if (bukuDAO.kurangiStok(buku.getId())) {
                        JOptionPane.showMessageDialog(this, "✅ Buku berhasil dipinjam via QR!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "❌ Stok buku habis!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else if (option == 1) { // Kembalikan
                    if (bukuDAO.tambahStok(buku.getId())) {
                        JOptionPane.showMessageDialog(this, "✅ Buku berhasil dikembalikan via QR!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "❌ Gagal mengembalikan buku!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "❌ Buku dengan QR code tersebut tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
