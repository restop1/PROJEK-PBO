package perpustakaanpro;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.List;

/**
 * MainForm - Dashboard utama modern dengan sidebar navigasi,
 * header bergaya, kartu statistik, dan tabel data buku yang dinamis.
 */
public class MainForm extends JFrame {

    private String role, username;
    private BukuDAO bukuDAO;
    private PeminjamanDAO peminjamanDAO;
    private JTable tableBuku;
    private DefaultTableModel tableModel;
    private JPanel contentArea;
    private JLabel lblStatBuku, lblStatPinjam, lblStatUser;
    private JButton btnPinjam;
    private java.util.List<JPanel> sidebarItems = new java.util.ArrayList<>();
    private static final String PAGE_DASHBOARD = "dashboard";
    private static final String PAGE_BOOKS = "books";
    private static final String PAGE_KELOLA_USER = "kelolaUser";
    private static final String PAGE_VERIFIKASI = "verifikasi";
    private static final String PAGE_KELOLA_PINJAM = "kelolaPinjam";

    private static final Color SIDEBAR_BG = new Color(8, 8, 20);
    private static final Color SIDEBAR_HOVER = new Color(18, 18, 40);
    private static final Color SIDEBAR_ACTIVE = new Color(28, 28, 60);

    public MainForm(String role, String username) {
        this.role = role;
        this.username = username;
        this.bukuDAO = new BukuDAO();
        this.peminjamanDAO = new PeminjamanDAO();
        this.peminjamanDAO.initTable();

        setTitle("Pinjam.in Library — Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(950, 580));
        setLocationRelativeTo(null);
        setUndecorated(true);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (getExtendedState() == JFrame.MAXIMIZED_BOTH) {
                    setShape(null);
                } else {
                    setShape(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                }
            }
        });
        setShape(new RoundRectangle2D.Float(0, 0, 1100, 680, 20, 20));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        root.setBackground(UITheme.BG_DARK);

        // ── TITLE BAR ──────────────────────────────────────────────
        root.add(buildTitleBar(), BorderLayout.NORTH);

        // ── SIDEBAR + CONTENT ──────────────────────────────────────
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UITheme.BG_DARK);
        mainArea.add(buildSidebar(), BorderLayout.WEST);

        contentArea = new JPanel(new CardLayout());
        contentArea.setBackground(UITheme.BG_SURFACE);
        JPanel dashboard = buildDashboardContent();
        JPanel books = buildBookContent();
        contentArea.add(dashboard, PAGE_DASHBOARD);
        contentArea.add(books, PAGE_BOOKS);
        
        if ("admin".equalsIgnoreCase(role)) {
            contentArea.add(new FormKelolaUser(), PAGE_KELOLA_USER);
            contentArea.add(new FormVerifikasiPeminjaman(role, username), PAGE_VERIFIKASI);
        }
        contentArea.add(new FormKelolaPeminjaman(role, username), PAGE_KELOLA_PINJAM);
        
        mainArea.add(contentArea, BorderLayout.CENTER);

        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);

        // Animasi fade in untuk content awal
        UITheme.fadeIn(dashboard, 500);
    }

    // ═══════════════════════════════════════════════════════════════
    //  TITLE BAR
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(12, 8, 35), getWidth(), 0, new Color(22, 14, 50));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 50));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 12));

        // Left: judul
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel title = new JLabel("PINJAM.IN LIBRARY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel version = new JLabel("v2.0");
        version.setFont(UITheme.FONT_SMALL);
        version.setForeground(UITheme.TEXT_MUTED);
        left.add(title); left.add(version);
        bar.add(left, BorderLayout.WEST);

        // Center: ukuran window drag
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

        // Right: user badge + tombol window
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JLabel userBadge = new JLabel("  " + username + "  (" + role.toUpperCase() + ")  ");
        userBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userBadge.setForeground(UITheme.ACCENT_BLUE);
        userBadge.setOpaque(true);
        userBadge.setBackground(new Color(99, 179, 237, 20));
        userBadge.setBorder(new UITheme.RoundedBorder(6, UITheme.BORDER_SUBTLE));
        right.add(userBadge);

        right.add(windowButton("─", new Color(241, 196, 15), e -> setState(JFrame.ICONIFIED)));
        right.add(windowButton("🗖", UITheme.ACCENT_GREEN, e -> {
            if (getExtendedState() == JFrame.MAXIMIZED_BOTH) {
                setExtendedState(JFrame.NORMAL);
            } else {
                java.awt.GraphicsEnvironment env = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
                setMaximizedBounds(env.getMaximumWindowBounds());
                setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
        }));
        right.add(windowButton("X", UITheme.ACCENT_RED, e -> System.exit(0)));
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    private JButton windowButton(String sym, Color hoverColor, ActionListener al) {
        JButton btn = new JButton(sym);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(UITheme.TEXT_MUTED);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setForeground(hoverColor); }
            @Override public void mouseExited(MouseEvent e)  { btn.setForeground(UITheme.TEXT_MUTED); }
        });
        btn.addActionListener(al);
        return btn;
    }

    // ═══════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, SIDEBAR_BG, 0, getHeight(), new Color(10, 8, 28));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // right border
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));

        // Section label
        addSidebarSection(sidebar, "📊 DASHBOARD");
        addSidebarItem(sidebar, "🏠", "Home", true, () -> showDashboard());

        addSidebarSection(sidebar, "📚 BUKU");
        addSidebarItem(sidebar, "📖", "Daftar Buku", false, () -> showBooks());
        if ("admin".equalsIgnoreCase(role)) {
            addSidebarItem(sidebar, "➕", "Tambah Buku", false, () -> {
                FormTambahBuku f = new FormTambahBuku(this, true, null);
                f.setVisible(true);
                refreshTable();
            });
            addSidebarItem(sidebar, "📊", "Export Excel", false, () -> doExport());
        }

        addSidebarSection(sidebar, "📋 PEMINJAMAN");
        if ("admin".equalsIgnoreCase(role)) {
            addSidebarItem(sidebar, "✅", "Verifikasi Pinjaman", false, () -> {
                showPage(PAGE_VERIFIKASI);
            });
        }
        addSidebarItem(sidebar, "📋", "admin".equalsIgnoreCase(role) ? "Kelola Pinjam" : "Riwayat Pinjam", false, () -> {
            showPage(PAGE_KELOLA_PINJAM);
        });

        if ("admin".equalsIgnoreCase(role)) {
            addSidebarSection(sidebar, "⚙️ ADMIN");
            addSidebarItem(sidebar, "👥", "Kelola User", false, () -> {
                showPage(PAGE_KELOLA_USER);
            });
        }

        sidebar.add(Box.createVerticalGlue());

        addSidebarSection(sidebar, "AKUN");
        addSidebarItem(sidebar, "", "Logout", false, () -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        return sidebar;
    }

    private void addSidebarSection(JPanel parent, String text) {
        JLabel lbl = new JLabel("  " + text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(UITheme.TEXT_MUTED);
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 16, 4, 0));
        parent.add(lbl);
    }

    private void addSidebarItem(JPanel parent, String icon, String label, boolean active, Runnable action) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        item.setOpaque(false);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Active indicator
        JPanel indicator = new JPanel();
        indicator.setOpaque(active);
        indicator.setBackground(UITheme.ACCENT_PURPLE);
        indicator.setPreferredSize(new Dimension(3, 42));
        item.add(indicator);

        JLabel ico = new JLabel("  " + icon + "  ");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
        item.add(ico);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(active ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY);
        item.add(lbl);

        item.putClientProperty("indicator", indicator);
        item.putClientProperty("label", lbl);
        item.putClientProperty("active", active);
        sidebarItems.add(item);

        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                item.setOpaque(true);
                item.setBackground(SIDEBAR_HOVER);
                lbl.setForeground(UITheme.TEXT_PRIMARY);
            }
            @Override public void mouseExited(MouseEvent e) {
                boolean isActive = Boolean.TRUE.equals(item.getClientProperty("active"));
                item.setOpaque(isActive);
                item.setBackground(isActive ? SIDEBAR_ACTIVE : UITheme.BG_DARK);
                lbl.setForeground(isActive ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY);
            }
            @Override public void mouseClicked(MouseEvent e) {
                setActiveSidebarItem(item);
                action.run();
            }
        });

        if (active) {
            item.setOpaque(true);
            item.setBackground(SIDEBAR_ACTIVE);
        }

        parent.add(item);
    }

    private void setActiveSidebarItem(JPanel activeItem) {
        for (JPanel item : sidebarItems) {
            boolean selected = item == activeItem;
            item.putClientProperty("active", selected);
            JPanel indicator = (JPanel) item.getClientProperty("indicator");
            JLabel lbl = (JLabel) item.getClientProperty("label");
            if (indicator != null) {
                indicator.setOpaque(selected);
                indicator.setBackground(selected ? UITheme.ACCENT_PURPLE : UITheme.BG_DARK);
                indicator.repaint();
            }
            item.setOpaque(selected);
            item.setBackground(selected ? SIDEBAR_ACTIVE : UITheme.BG_DARK);
            if (lbl != null) {
                lbl.setForeground(selected ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY);
            }
        }
    }

    private void showPage(String page) {
        CardLayout cl = (CardLayout) contentArea.getLayout();
        cl.show(contentArea, page);
        if (PAGE_DASHBOARD.equals(page)) {
            updateStats();
        } else if (PAGE_BOOKS.equals(page)) {
            refreshTable();
        }
    }

    private void showBooks() {
        showPage(PAGE_BOOKS);
    }

    private void showDashboard() {
        showPage(PAGE_DASHBOARD);
    }

    // ═══════════════════════════════════════════════════════════════
    //  KONTEN DASHBOARD
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildDashboardContent() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(UITheme.BG_SURFACE);

        // ── Header Content ─────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout()) {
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
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 90));
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        JPanel leftHeader = new JPanel(new GridLayout(2, 1, 0, 4));
        leftHeader.setOpaque(false);
        JLabel lblTitle = new JLabel("Dashboard Perpustakaan");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        
        String greeting = getTimeGreeting();
        JLabel lblGreeting = new JLabel(greeting + ", " + username + " 👋");
        lblGreeting.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblGreeting.setForeground(UITheme.ACCENT_TEAL);
        leftHeader.add(lblTitle);
        leftHeader.add(lblGreeting);
        header.add(leftHeader, BorderLayout.WEST);

        // Pencarian di header
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        searchPanel.setOpaque(false);
        JTextField txtCariDashboard = UITheme.createTextField();
        txtCariDashboard.setPreferredSize(new Dimension(220, 36));
        txtCariDashboard.putClientProperty("JTextField.placeholderText", "Cari judul, penulis...");

        JButton btnCari = UITheme.createButton("🔍 Cari", UITheme.ACCENT_BLUE);
        JButton btnReset = UITheme.createButton("Reset", UITheme.BG_FIELD);
        btnReset.setForeground(UITheme.TEXT_SECONDARY);

        btnCari.addActionListener(e -> {
            List<Buku> list = bukuDAO.cariBuku(txtCariDashboard.getText());
            refreshTableWithList(list);
        });
        btnReset.addActionListener(e -> {
            txtCariDashboard.setText("");
            refreshTable();
        });

        searchPanel.add(txtCariDashboard);
        searchPanel.add(btnCari);
        searchPanel.add(btnReset);
        header.add(searchPanel, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        // ── Body ───────────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(0, 0));
        body.setBackground(UITheme.BG_SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Stat cards
        JPanel statsRow = buildStatsRow();
        body.add(statsRow, BorderLayout.NORTH);

        // Tabel buku
        JPanel tablePanel = buildTablePanel();
        body.add(tablePanel, BorderLayout.CENTER);

        main.add(body, BorderLayout.CENTER);

        // ── Action Bar (bawah) ─────────────────────────────────────
        main.add(buildActionBar(), BorderLayout.SOUTH);

        return main;
    }

    private JPanel buildBookContent() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(UITheme.BG_SURFACE);

        JPanel header = new JPanel(new BorderLayout()) {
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
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 75));
        header.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JLabel lblTitle = new JLabel("Daftar Buku");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        header.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        searchPanel.setOpaque(false);
        JTextField txtCariBooks = UITheme.createTextField();
        txtCariBooks.setPreferredSize(new Dimension(220, 36));
        txtCariBooks.putClientProperty("JTextField.placeholderText", "Cari judul, penulis...");

        JButton btnCari = UITheme.createButton("🔍 Cari", UITheme.ACCENT_BLUE);
        JButton btnReset = UITheme.createButton("Reset", UITheme.BG_FIELD);
        btnReset.setForeground(UITheme.TEXT_SECONDARY);

        btnCari.addActionListener(e -> {
            List<Buku> list = bukuDAO.cariBuku(txtCariBooks.getText());
            refreshTableWithList(list);
        });
        btnReset.addActionListener(e -> {
            txtCariBooks.setText("");
            refreshTable();
        });

        searchPanel.add(txtCariBooks);
        searchPanel.add(btnCari);
        searchPanel.add(btnReset);
        header.add(searchPanel, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 0));
        body.setBackground(UITheme.BG_SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel tablePanel = buildTablePanel();
        body.add(tablePanel, BorderLayout.CENTER);

        main.add(body, BorderLayout.CENTER);
        main.add(buildActionBar(), BorderLayout.SOUTH);
        return main;
    }

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        lblStatBuku  = new JLabel("0");
        lblStatPinjam = new JLabel("0");
        lblStatUser  = new JLabel(username.toUpperCase());

        row.add(buildStatCard("", "Total Buku", lblStatBuku, UITheme.ACCENT_PURPLE));
        row.add(buildStatCard("", "Dipinjam", lblStatPinjam, UITheme.ACCENT_BLUE));
        row.add(buildStatCard("", "Login Sebagai", lblStatUser, UITheme.ACCENT_TEAL));

        updateStats();
        return row;
    }

    private JPanel buildStatCard(String icon, String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(10, 0)) {
            private Timer hoverTimer;
            private float hoverScale = 1f;
            
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int scaleAmount = (int)(4 * (hoverScale - 1f));
                // Gradient card
                GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_CARD, 0, h, blend(UITheme.BG_CARD, accent, 0.08f));
                g2.setPaint(gp);
                g2.fillRoundRect(scaleAmount, scaleAmount, w-scaleAmount*2, h-scaleAmount*2, 14, 14);
                // left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(scaleAmount, 16+scaleAmount, 5, h-32-scaleAmount*2, 4, 4);
                // border
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
                g2.drawRoundRect(scaleAmount, scaleAmount, w-scaleAmount*2-1, h-scaleAmount*2-1, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setPreferredSize(new Dimension(0, 95));
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { animateHover(card, true); }
            @Override public void mouseExited(MouseEvent e) { animateHover(card, false); }
        });

        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        card.add(ico, BorderLayout.WEST);

        JPanel info = new JPanel(new BorderLayout(0, 5));
        info.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_MUTED);
        info.add(lbl, BorderLayout.NORTH);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accent);
        info.add(valueLabel, BorderLayout.CENTER);
        card.add(info, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        // Table label
        JLabel tblLabel = new JLabel("Daftar Koleksi Buku");
        tblLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tblLabel.setForeground(UITheme.TEXT_PRIMARY);
        tblLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(tblLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Judul", "Penulis", "Penerbit", "Tahun", "ISBN", "Stok", "Harga", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tableBuku = new JTable(tableModel);
        UITheme.styleTable(tableBuku);

        // Alternating row colors
        tableBuku.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setOpaque(true);

                // Kolom Harga : Format ribuan (Rp)
                if (col == 7 && value != null) {
                    try {
                        double harga = Double.parseDouble(value.toString());
                        if (harga == (long) harga) {
                            setText(String.format("Rp %,d", (long) harga).replace(',', '.'));
                        } else {
                            setText(String.format("Rp %,.2f", harga).replace(',', '.'));
                        }
                    } catch (Exception e) {}
                }

                // Kolom Status : warna badge sederhana
                if (col == 8 && value != null) {
                    String status = value.toString().toLowerCase();
                    switch (status) {
                        case "tersedia": setForeground(UITheme.ACCENT_GREEN); break;
                        case "dipinjam": setForeground(UITheme.ACCENT_BLUE); break;
                        default: setForeground(UITheme.TEXT_SECONDARY); break;
                    }
                }
                return this;
            }
        });

        // Column widths
        int[] widths = {40, 200, 130, 120, 60, 110, 50, 90, 80};
        for (int i = 0; i < widths.length; i++) {
            tableBuku.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane sp = UITheme.createScrollPane(tableBuku);
        panel.add(sp, BorderLayout.CENTER);

        loadDataBuku();
        return panel;
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.BG_CARD);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.drawLine(0, 0, getWidth(), 0);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 60));
        bar.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        left.setOpaque(false);
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.setOpaque(false);

        if ("admin".equalsIgnoreCase(role)) {
            JButton btnEdit   = UITheme.createButton("Edit", UITheme.ACCENT_YELLOW);
            JButton btnHapus  = UITheme.createButton("Hapus", UITheme.ACCENT_RED);

            btnEdit.addActionListener(e -> doEdit());
            btnHapus.addActionListener(e -> doHapus());

            left.add(btnEdit);
            left.add(Box.createHorizontalStrut(10));
            left.add(btnHapus);
        } else {
            btnPinjam = UITheme.createButton("Pinjam Buku", UITheme.ACCENT_BLUE);
            btnPinjam.setToolTipText("Pilih buku pada halaman Daftar Buku lalu klik Pinjam");
            btnPinjam.addActionListener(e -> startBookLoan());
            left.add(btnPinjam);
        }

        JButton btnLogout  = UITheme.createButton("Logout", UITheme.BG_FIELD);
        btnLogout.setForeground(UITheme.TEXT_SECONDARY);

        btnLogout.addActionListener(e -> { new LoginForm().setVisible(true); dispose(); });

        right.add(btnLogout);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ═══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ═══════════════════════════════════════════════════════════════
    private void doEdit() {
        int row = tableBuku.getSelectedRow();
        if (row == -1) { showInfo("Pilih buku yang akan diedit terlebih dahulu!"); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        Buku b = getBukuFromTable(row, id);
        new FormTambahBuku(this, true, b).setVisible(true);
        refreshTable();
    }

    private void doHapus() {
        int row = tableBuku.getSelectedRow();
        if (row == -1) { showInfo("Pilih buku yang akan dihapus terlebih dahulu!"); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Hapus buku ini?</b><br>Tindakan ini tidak dapat dibatalkan.</html>",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            bukuDAO.hapusBuku(id);
            refreshTable();
        }
    }

    private void startBookLoan() {
        int row = tableBuku.getSelectedRow();
        if (row == -1) {
            showInfo("Silakan pilih buku pada halaman Daftar Buku terlebih dahulu.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        Buku buku = bukuDAO.getBukuById(id);
        if (buku == null) {
            showInfo("Buku tidak ditemukan. Silakan refresh tabel dan coba lagi.");
            return;
        }

        if (!bukuDAO.cekStokTersedia(id)) {
            showInfo("Stok buku habis! Pilih buku lain atau tunggu stok tersedia.");
            return;
        }

        new FormPinjamBuku(this, true, buku, username).setVisible(true);
        refreshTable();
    }

    private void doExport() {
        JFileChooser jfc = new JFileChooser();
        jfc.setDialogTitle("Simpan File Excel");
        int res = jfc.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = jfc.getSelectedFile();
            String path = file.getAbsolutePath();
            if (!path.endsWith(".xlsx")) path += ".xlsx";
            ExcelExporter.exportBukuToExcel(bukuDAO.getAllBuku(), path);
            showInfo("Export berhasil!\nDisimpan di: " + path);
        }
    }

    private void ajukanPinjam() {
        int row = tableBuku.getSelectedRow();
        if (row == -1) { showInfo("Pilih buku dari tabel terlebih dahulu!"); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        String judul = tableModel.getValueAt(row, 1).toString();
        
        // Cek stok buku sebelum mengajukan pinjaman
        if (!bukuDAO.cekStokTersedia(id)) {
            showInfo("Stok buku habis!\nBuku '" + judul + "' tidak tersedia untuk dipinjam.");
            return;
        }
        
        System.out.println("\n>>> USER " + username + " SUBMITTING LOAN REQUEST <<<");
        System.out.println("  Buku ID: " + id);
        System.out.println("  Judul: " + judul);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html>Ajukan pinjaman untuk:<br><b>" + judul + "</b></html>",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            System.out.println("  [CONFIRM] User confirmed the loan request");
            peminjamanDAO.ajukanPinjaman(username, id, 1);
            System.out.println(">>> END OF SUBMISSION <<<\n");
            showInfo("Permintaan peminjaman berhasil dikirim.\nMenunggu verifikasi admin.");
        } else {
            System.out.println("  [CANCELLED] User cancelled the loan request\n");
        }
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, "<html>" + msg.replace("\n","<br>") + "</html>",
            "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private String getTimeGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "Selamat Pagi";
        if (hour < 17) return "Selamat Siang";
        if (hour < 19) return "Selamat Sore";
        return "Selamat Malam";
    }

    // ═══════════════════════════════════════════════════════════════
    //  DATA
    // ═══════════════════════════════════════════════════════════════
    private void loadDataBuku() { refreshTableWithList(bukuDAO.getAllBuku()); }

    private void refreshTable() {
        loadDataBuku();
        updateStats();
    }

    private void refreshTableWithList(List<Buku> list) {
        tableModel.setRowCount(0);
        for (Buku b : list) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getJudul(), b.getPenulis(), b.getPenerbit(),
                b.getTahunTerbit(), b.getIsbn(), b.getStok(), b.getHarga(), b.getStatus()
            });
        }
    }

    private void updateStats() {
        List<Buku> all = bukuDAO.getAllBuku();
        int activeBorrows = peminjamanDAO.countActiveBorrows();
        lblStatBuku.setText(String.valueOf(all.size()));
        lblStatPinjam.setText(String.valueOf(activeBorrows));
    }

    private Buku getBukuFromTable(int row, int id) {
        Buku b = new Buku();
        b.setId(id);
        b.setJudul(tableModel.getValueAt(row, 1).toString());
        b.setPenulis(tableModel.getValueAt(row, 2).toString());
        b.setPenerbit(tableModel.getValueAt(row, 3).toString());
        b.setTahunTerbit(Integer.parseInt(tableModel.getValueAt(row, 4).toString()));
        b.setIsbn(tableModel.getValueAt(row, 5).toString());
        b.setStok(Integer.parseInt(tableModel.getValueAt(row, 6).toString()));
        b.setHarga(Double.parseDouble(tableModel.getValueAt(row, 7).toString()));
        b.setStatus(tableModel.getValueAt(row, 8).toString());
        return b;
    }

    private void animateHover(JPanel card, boolean entering) {
        Timer timer = new Timer(15, null);
        timer.addActionListener(e -> {
            Object scaleObj = card.getClientProperty("hoverScale");
            float currentScale = scaleObj != null ? (Float) scaleObj : 1f;
            float targetScale = entering ? 1.05f : 1f;
            float step = (targetScale - currentScale) * 0.2f;
            float newScale = currentScale + step;
            
            if ((entering && newScale >= targetScale - 0.01f) || (!entering && newScale <= targetScale + 0.01f)) {
                newScale = targetScale;
                ((Timer)e.getSource()).stop();
            }
            card.putClientProperty("hoverScale", newScale);
            card.repaint();
        });
        timer.start();
    }

    private static Color blend(Color c1, Color c2, float ratio) {
        return new Color(
            (int)(c1.getRed() * (1 - ratio) + c2.getRed() * ratio),
            (int)(c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio),
            (int)(c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio)
        );
    }
}
