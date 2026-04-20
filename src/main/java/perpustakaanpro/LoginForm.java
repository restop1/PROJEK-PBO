package perpustakaanpro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.RadialGradientPaint;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

// Explicit imports even if in same package to help IDE indexing
import perpustakaanpro.UITheme;
import perpustakaanpro.PasswordUtil;

/**
 * LoginForm - Halaman login modern dengan animasi partikel dan glassmorphism.
 */
public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnKeluar;
    private JLabel lblStatus;
    private Timer particleTimer;
    private float[] px, py, pvx, pvy;
    private int[] ps;
    private static final int PARTICLE_COUNT = 60;

    public LoginForm() {
        UITheme.applyLookAndFeel();
        setTitle("Login — Pinjam.in Library");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
        setUndecorated(true);
        
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (getExtendedState() == JFrame.MAXIMIZED_BOTH) {
                    setShape(null);
                } else {
                    setShape(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24));
                }
            }
        });
        setShape(new RoundRectangle2D.Float(0, 0, 900, 560, 24, 24));

        initParticles();

        // Root panel dengan background + partikel
        JPanel root = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Background gradient
                GradientPaint bg = new GradientPaint(0, 0, new Color(8, 7, 22), getWidth(), getHeight(), new Color(18, 12, 45));
                g2.setPaint(bg);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Orbs blur efek
                drawOrb(g2, getWidth() * 0.15f, getHeight() * 0.3f, 200, new Color(99, 60, 200, 35));
                drawOrb(g2, getWidth() * 0.85f, getHeight() * 0.7f, 240, new Color(30, 120, 220, 30));
                drawOrb(g2, getWidth() * 0.5f, getHeight() * 0.1f, 150, new Color(180, 60, 200, 20));

                // Partikel
                g2.setColor(new Color(180, 160, 255, 70));
                for (int i = 0; i < PARTICLE_COUNT; i++) {
                    int r = ps[i];
                    g2.fillOval((int)px[i] - r, (int)py[i] - r, r*2, r*2);
                }

                // Garis koneksi antar partikel dekat
                g2.setStroke(new BasicStroke(0.5f));
                for (int i = 0; i < PARTICLE_COUNT; i++) {
                    for (int j = i + 1; j < PARTICLE_COUNT; j++) {
                        double dx = px[i] - px[j], dy = py[i] - py[j];
                        double dist = Math.sqrt(dx*dx + dy*dy);
                        if (dist < 100) {
                            int alpha = (int)(60 * (1 - dist / 100));
                            g2.setColor(new Color(130, 100, 255, alpha));
                            g2.drawLine((int)px[i], (int)py[i], (int)px[j], (int)py[j]);
                        }
                    }
                }
                g2.dispose();
            }

            private void drawOrb(Graphics2D g2, float cx, float cy, float r, Color c) {
                RadialGradientPaint rgp = new RadialGradientPaint(cx, cy, r,
                    new float[]{0f, 1f}, new Color[]{c, new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)});
                g2.setPaint(rgp);
                g2.fillOval((int)(cx-r), (int)(cy-r), (int)(r*2), (int)(r*2));
            }
        };
        root.setOpaque(true);

        // Drag window
        MouseAdapter drag = new MouseAdapter() {
            Point start;
            @Override public void mousePressed(MouseEvent e) { start = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - start.x, loc.y + e.getY() - start.y);
            }
        };
        root.addMouseListener(drag);
        root.addMouseMotionListener(drag);

        // === TITLE BAR (WINDOW CONTROLS) ===
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 10));
        topBar.add(windowButton("─", new Color(241, 196, 15), e -> setState(JFrame.ICONIFIED)));
        topBar.add(windowButton("🗖", UITheme.ACCENT_GREEN, e -> {
            if (getExtendedState() == JFrame.MAXIMIZED_BOTH) {
                setExtendedState(JFrame.NORMAL);
            } else {
                java.awt.GraphicsEnvironment env = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
                setMaximizedBounds(env.getMaximumWindowBounds());
                setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
        }));
        topBar.add(windowButton("X", UITheme.ACCENT_RED, e -> System.exit(0)));

        GridBagConstraints gbcTop = new GridBagConstraints();
        gbcTop.gridx = 0; gbcTop.gridy = 0; gbcTop.gridwidth = 3;
        gbcTop.weightx = 1; gbcTop.weighty = 0;
        gbcTop.fill = GridBagConstraints.HORIZONTAL;
        gbcTop.anchor = GridBagConstraints.NORTHEAST;
        root.add(topBar, gbcTop);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;

        // === PANEL KIRI (Branding) ===
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.45;
        JPanel leftPanel = buildBrandPanel();
        root.add(leftPanel, gbc);

        // === DIVIDER ===
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0;
        JPanel divider = new JPanel();
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(1, 1));
        root.add(divider, gbc);

        // === PANEL KANAN (Form) ===
        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0.55;
        JPanel rightPanel = buildFormPanel();
        root.add(rightPanel, gbc);

        setContentPane(root);

        startParticleAnimation(root);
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

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                // transparent, bg sudah di root
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 30));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = GridBagConstraints.RELATIVE;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = new Insets(6, 0, 6, 0);

        // Ikon buku dari teks
        JLabel ico = new JLabel("", SwingConstants.LEFT);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        panel.add(ico, gc);

        JLabel title = new JLabel("<html><span style='font-size:28px;font-weight:bold;color:#C9B8FF'>Pinjam.in</span><br><span style='font-size:32px;font-weight:bold;color:#7EB8F7'>Library</span></html>");
        title.setFont(UITheme.FONT_TITLE);
        panel.add(title, gc);

        gc.insets = new Insets(12, 0, 6, 0);
        JLabel tagline = new JLabel("<html><div style='color:#8888CC;font-size:13px;line-height:1.7'>Pinjam hari ini,<br>pintar esok hari</div></html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(tagline, gc);

        // Separator dekoratif
        gc.insets = new Insets(20, 0, 20, 0);
        JPanel sep = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(99, 60, 200, 0),
                    getWidth()/2f, 0, new Color(99, 179, 237, 180),
                    true);
                g2.setPaint(gp);
                g2.fillRect(0, 4, getWidth(), 2);
                g2.dispose();
            }
        };
        sep.setOpaque(false);
        sep.setPreferredSize(new Dimension(200, 10));
        panel.add(sep, gc);

        return panel;
    }

    private JPanel buildFormPanel() {
        // Panel utama form dengan glassmorphism card
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 50));

        // Card glass
        JPanel card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Glass fill
                g2.setColor(new Color(28, 22, 60, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                // Top glow line
                GradientPaint gp = new GradientPaint(0, 0, new Color(99, 179, 237, 0),
                    getWidth()/2f, 0, new Color(159, 122, 234, 120), true);
                g2.setPaint(gp);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.dispose();
            }
            @Override public boolean isOptimizedDrawingEnabled() { return false; }
        };
        card.setOpaque(false);

        // Gunakan layout yang mudah dikontrol
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(38, 36, 38, 36));

        // Title
        JLabel lblWelcome = new JLabel("Selamat Datang 👋");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(UITheme.TEXT_PRIMARY);
        lblWelcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblWelcome);

        card.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel lblSub = new JLabel("Masuk ke akun Pinjam.in Library Anda");
        lblSub.setFont(UITheme.FONT_SUBTITLE);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblSub);

        card.add(Box.createRigidArea(new Dimension(0, 30)));

        // Username
        JLabel lblUser = UITheme.createLabel("USERNAME", UITheme.FONT_LABEL, UITheme.TEXT_SECONDARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblUser);
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        txtUsername = UITheme.createTextField();
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(txtUsername);

        card.add(Box.createRigidArea(new Dimension(0, 18)));

        // Password
        JLabel lblPass = UITheme.createLabel("PASSWORD", UITheme.FONT_LABEL, UITheme.TEXT_SECONDARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblPass);
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        txtPassword = UITheme.createPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(txtPassword);

        card.add(Box.createRigidArea(new Dimension(0, 10)));

        // Status label
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(UITheme.ACCENT_RED);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblStatus);

        card.add(Box.createRigidArea(new Dimension(0, 20)));

        // Tombol Login
        btnLogin = UITheme.createButton("  Masuk  ›", UITheme.ACCENT_PURPLE);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(btnLogin);

        card.add(Box.createRigidArea(new Dimension(0, 12)));

        // Tombol Keluar
        btnKeluar = UITheme.createButton("Keluar", UITheme.BG_FIELD);
        btnKeluar.setForeground(UITheme.TEXT_SECONDARY);
        btnKeluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnKeluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(btnKeluar);

        card.add(Box.createRigidArea(new Dimension(0, 20)));

        // Footer
        JLabel lblFoot = new JLabel("© 2026 Pinjam.in Library System");
        lblFoot.setFont(UITheme.FONT_SMALL);
        lblFoot.setForeground(UITheme.TEXT_MUTED);
        lblFoot.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblFoot);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weightx = gc.weighty = 1;
        wrapper.add(card, gc);

        // Actions
        btnLogin.addActionListener(e -> loginAction());
        btnKeluar.addActionListener(e -> System.exit(0));
        txtPassword.addActionListener(e -> loginAction()); // Enter di password langsung login
        txtUsername.addActionListener(e -> txtPassword.requestFocus());

        return wrapper;
    }

    private void loginAction() {
        String username = txtUsername.getText().trim();
        String passStr = new String(txtPassword.getPassword());

        if (username.isEmpty() || passStr.isEmpty()) {
            lblStatus.setText("⚠ Username dan password tidak boleh kosong!");
            return;
        }

        lblStatus.setText("⟳ Memeriksa kredensial...");
        lblStatus.setForeground(UITheme.ACCENT_BLUE);

        // Jalankan di thread terpisah supaya UI tidak freeze
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(
                         "SELECT role FROM users WHERE username=? AND password=?")) {
                    pstmt.setString(1, username);
                    pstmt.setString(2, PasswordUtil.hashPassword(passStr));
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) return rs.getString("role");
                } catch (Exception ex) {
                    return "ERROR: " + ex.getMessage();
                }
                return null;
            }
            @Override protected void done() {
                try {
                    String role = get();
                    if (role == null) {
                        lblStatus.setText("Username atau password salah!");
                        lblStatus.setForeground(UITheme.ACCENT_RED);
                        shakeComponent(txtPassword);
                    } else if (role.startsWith("ERROR")) {
                        lblStatus.setText("" + role);
                        lblStatus.setForeground(UITheme.ACCENT_RED);
                    } else {
                        lblStatus.setText("Login berhasil!");
                        lblStatus.setForeground(UITheme.ACCENT_GREEN);
                        Timer delay = new Timer(500, ev -> {
                            new MainForm(role, username).setVisible(true);
                            dispose();
                        });
                        delay.setRepeats(false);
                        delay.start();
                    }
                } catch (Exception ex) {
                    lblStatus.setText("Error: " + ex.getMessage());
                    lblStatus.setForeground(UITheme.ACCENT_RED);
                }
            }
        };
        worker.execute();
    }

    /** Efek getar pada komponen */
    private void shakeComponent(JComponent comp) {
        final Point origin = comp.getLocation();
        Timer t = new Timer(30, null);
        int[] count = {0};
        int[] dx = {-6, 6, -5, 5, -3, 3, -1, 1, 0};
        t.addActionListener(e -> {
            if (count[0] >= dx.length) {
                t.stop();
                if (comp.isShowing()) comp.setLocation(origin);
            } else {
                if (comp.isShowing()) {
                    comp.setLocation(origin.x + dx[count[0]], origin.y);
                    count[0]++;
                } else {
                    t.stop();
                }
            }
        });
        t.start();
    }

    private void initParticles() {
        px = new float[PARTICLE_COUNT];
        py = new float[PARTICLE_COUNT];
        pvx = new float[PARTICLE_COUNT];
        pvy = new float[PARTICLE_COUNT];
        ps = new int[PARTICLE_COUNT];
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            px[i] = (float)(Math.random() * 900);
            py[i] = (float)(Math.random() * 560);
            pvx[i] = (float)(Math.random() * 0.6 - 0.3);
            pvy[i] = (float)(Math.random() * 0.6 - 0.3);
            ps[i] = (int)(Math.random() * 2.5 + 1);
        }
    }

    private void startParticleAnimation(JPanel root) {
        particleTimer = new Timer(30, e -> {
            for (int i = 0; i < PARTICLE_COUNT; i++) {
                px[i] += pvx[i];
                py[i] += pvy[i];
                if (px[i] < 0 || px[i] > getWidth()) pvx[i] = -pvx[i];
                if (py[i] < 0 || py[i] > getHeight()) pvy[i] = -pvy[i];
            }
            root.repaint();
        });
        particleTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (particleTimer != null) particleTimer.stop();
            }
        });
    }
}
