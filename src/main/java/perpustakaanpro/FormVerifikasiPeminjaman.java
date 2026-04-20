package perpustakaanpro;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * FormVerifikasiPeminjaman - Dialog khusus untuk verifikasi (Setujui/Tolak) 
 * peminjaman buku yang statusnya masih "Menunggu".
 */
public class FormVerifikasiPeminjaman extends JPanel {

    private JPanel root;
    private String role, username;
    private PeminjamanDAO peminjamanDAO;
    private BukuDAO bukuDAO;
    private JTable tablePeminjaman;
    private DefaultTableModel tableModel;

    public FormVerifikasiPeminjaman(String role, String username) {
        this.role = role;
        this.username = username;
        this.peminjamanDAO = new PeminjamanDAO();
        this.bukuDAO = new BukuDAO();

        setLayout(new BorderLayout());
        setOpaque(false);

        // Root
        root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        root.setOpaque(false);

        // ── Title Bar ──────────────────────────────────────────────
        JPanel titleBar = new JPanel(new BorderLayout()) {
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
        titleBar.setOpaque(false);
        titleBar.setPreferredSize(new Dimension(0, 75));
        titleBar.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        left.setOpaque(false);
        JLabel t = new JLabel("Verifikasi Permintaan Peminjaman");
        t.setFont(UITheme.FONT_HEADER);
        t.setForeground(UITheme.TEXT_PRIMARY);
        left.add(t);
        titleBar.add(left, BorderLayout.WEST);

        root.add(titleBar, BorderLayout.NORTH);

        // ── Content ────────────────────────────────────────────────
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel infoLabel = UITheme.createLabel("Daftar buku yang menunggu persetujuan (Status: Menunggu):", UITheme.FONT_SUBTITLE, UITheme.TEXT_SECONDARY);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        content.add(infoLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Peminjam", "Judul Buku", "Jumlah", "Tgl Request", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablePeminjaman = new JTable(tableModel);
        UITheme.styleTable(tablePeminjaman);

        tablePeminjaman.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (isSelected) {
                    setBackground(new Color(159, 122, 234, 55));
                    setForeground(UITheme.TEXT_PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? UITheme.BG_SURFACE : UITheme.BG_CARD);
                    setForeground(UITheme.TEXT_SECONDARY);
                }
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                
                if (col == 4) {
                    setForeground(UITheme.ACCENT_YELLOW);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                }
                return this;
            }
        });

        int[] widths = {40, 120, 280, 50, 120, 100};
        for (int i = 0; i < widths.length; i++) {
            tablePeminjaman.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        content.add(UITheme.createScrollPane(tablePeminjaman), BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        // ── Action Bar ──────────────────────────────────────────────
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BG_CARD);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.BORDER_SUBTLE);
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 65));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel buttonsLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonsLeft.setOpaque(false);

        JButton btnSetuju = UITheme.createButton("Setujui Pinjaman", UITheme.ACCENT_GREEN);
        JButton btnTolak  = UITheme.createButton("Tolak", UITheme.ACCENT_RED);
        
        btnSetuju.addActionListener(e -> updateStatus("Dipinjam"));
        btnTolak.addActionListener(e -> updateStatus("Ditolak"));

        buttonsLeft.add(btnSetuju);
        buttonsLeft.add(btnTolak);

        JPanel buttonsRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsRight.setOpaque(false);
        
        JButton btnRefresh = UITheme.createButton("Refresh", UITheme.BG_FIELD);
        btnRefresh.setForeground(UITheme.TEXT_SECONDARY);
        btnRefresh.addActionListener(e -> loadData());
        
        buttonsRight.add(btnRefresh);

        bar.add(buttonsLeft, BorderLayout.WEST);
        bar.add(buttonsRight, BorderLayout.EAST);
        root.add(bar, BorderLayout.SOUTH);

        add(root, BorderLayout.CENTER);
        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        // Selalu ambil semua data karena ini khusus Admin
        List<Peminjaman> list = peminjamanDAO.getRiwayat(null);
        System.out.println("DEBUG: FormVerifikasiPeminjaman.loadData() - Total peminjaman dari DB: " + list.size());
        
        int menungguCount = 0;
        for (Peminjaman p : list) {
            String status = p.getStatus() != null ? p.getStatus() : "";
            // Hanya tampilkan yang Menunggu
            if (status.equalsIgnoreCase("Menunggu")) {
                System.out.println("  ✓ Found 'Menunggu': ID=" + p.getId() + ", User=" + p.getUsername() + ", Buku=" + p.getJudulBuku());
                tableModel.addRow(new Object[]{
                    p.getId(), p.getUsername(), p.getJudulBuku(),
                    p.getJumlah(), p.getTanggalPinjam(), "Menunggu"
                });
                menungguCount++;
            }
        }
        System.out.println("  Total yang ditampilkan di tabel: " + menungguCount);
    }

    private void updateStatus(String newStatus) {
        int row = tablePeminjaman.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih permintaan peminjaman dari tabel terlebih dahulu!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String peminjam = tableModel.getValueAt(row, 1).toString();
        
        // Jika menyetujui peminjaman, cek stok terlebih dahulu
        if (newStatus.equals("Dipinjam")) {
            int bukuId = peminjamanDAO.getBukuIdFromPeminjaman(id);
            if (bukuId == -1) {
                JOptionPane.showMessageDialog(this, "Error: Tidak dapat menemukan data buku!",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!bukuDAO.cekStokTersedia(bukuId)) {
                JOptionPane.showMessageDialog(this, "Stok buku habis! Tidak dapat menyetujui peminjaman.",
                    "Stok Habis", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin " + (newStatus.equals("Dipinjam") ? "MENYETUJUI" : "MENOLAK") 
            + " peminjaman oleh " + peminjam + "?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            // Jika menyetujui, kurangi stok buku
            boolean success = true;
            if (newStatus.equals("Dipinjam")) {
                int bukuId = peminjamanDAO.getBukuIdFromPeminjaman(id);
                success = bukuDAO.kurangiStok(bukuId);
                if (!success) {
                    JOptionPane.showMessageDialog(this, "Error: Gagal mengurangi stok buku!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            peminjamanDAO.updateStatus(id, newStatus);
            loadData();
            JOptionPane.showMessageDialog(this,
                "Permintaan berhasil " + (newStatus.equals("Dipinjam") ? "disetujui." : "ditolak."),
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
