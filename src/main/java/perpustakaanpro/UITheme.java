package perpustakaanpro;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * UITheme - Kelas pusat tema UI/UX modern untuk PerpustakaanPro.
 * Menyediakan warna, font, dan komponen reusable bergaya dark glass-morphism.
 */
public class UITheme {

    // === WARNA PALETTE ===
    public static final Color BG_DARK       = new Color(10, 10, 22);
    public static final Color BG_SURFACE    = new Color(20, 20, 40);
    public static final Color BG_CARD       = new Color(28, 28, 52);
    public static final Color BG_FIELD      = new Color(38, 38, 65);
    public static final Color BG_FIELD_HOV  = new Color(50, 50, 80);
    public static final Color ACCENT_BLUE   = new Color(99, 179, 237);
    public static final Color ACCENT_PURPLE = new Color(159, 122, 234);
    public static final Color ACCENT_TEAL   = new Color(79, 209, 197);
    public static final Color ACCENT_GREEN  = new Color(72, 199, 142);
    public static final Color ACCENT_RED    = new Color(252, 129, 74);
    public static final Color ACCENT_YELLOW = new Color(246, 224, 94);
    public static final Color TEXT_PRIMARY  = new Color(237, 237, 255);
    public static final Color TEXT_SECONDARY= new Color(148, 148, 190);
    public static final Color TEXT_MUTED    = new Color(90, 90, 130);
    public static final Color BORDER_SUBTLE = new Color(50, 50, 85);
    public static final Color BORDER_GLOW   = new Color(99, 179, 237, 80);

    // === GRADIENT HEADER ===
    public static final Color GRAD_START    = new Color(15, 10, 40);
    public static final Color GRAD_END      = new Color(30, 20, 70);

    // === FONT ===
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE  = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_LABEL     = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_INPUT     = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BTN       = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TABLE_H   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TABLE     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADER    = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);

    /**
     * Terapkan Look and Feel system yang tersedia, atau tetap gunakan default.
     */
    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("OptionPane.background", BG_CARD);
            UIManager.put("Panel.background", BG_CARD);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
            UIManager.put("Button.background", BG_FIELD);
            UIManager.put("Button.foreground", TEXT_PRIMARY);
            UIManager.put("Button.font", FONT_BTN);
        } catch (Exception e) {
            // Ignore, fallback to default
        }
    }

    /**
     * Animasi fade in untuk komponen.
     */
    public static void fadeIn(Component comp, int duration) {
        comp.setVisible(true);
        Timer timer = new Timer(20, null);
        float[] alpha = {0f};
        timer.addActionListener(e -> {
            alpha[0] += 0.05f;
            if (alpha[0] >= 1f) {
                alpha[0] = 1f;
                timer.stop();
            }
            if (comp instanceof JComponent) {
                ((JComponent)comp).putClientProperty("alpha", alpha[0]);
                comp.repaint();
            }
        });
        timer.setInitialDelay(0);
        timer.start();
    }

    /**
     * Animasi slide in dari kiri untuk panel.
     */
    public static void slideInLeft(JPanel panel, int duration) {
        panel.setVisible(true);
        Timer timer = new Timer(10, null);
        int[] offset = { -panel.getWidth() };
        timer.addActionListener(e -> {
            offset[0] += 10;
            if (offset[0] >= 0) {
                offset[0] = 0;
                timer.stop();
            }
            panel.setLocation(offset[0], panel.getY());
        });
        timer.start();
    }

    /**
     * Buat tombol modern dengan gradient hover effect.
     */
    public static JButton createButton(String text, Color baseColor) {
        JButton btn = new JButton(text) {
            private float hoverAlpha = 0f;
            private Timer hoverTimer;

            {
                setContentAreaFilled(false);
                setFocusPainted(false);
                setOpaque(false);
                setForeground(Color.WHITE);
                setFont(FONT_BTN);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));

                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) {
                        if (hoverTimer != null) hoverTimer.stop();
                        hoverTimer = new Timer(15, ev -> {
                            hoverAlpha = Math.min(1f, hoverAlpha + 0.1f);
                            repaint();
                            if (hoverAlpha >= 1f) ((Timer)ev.getSource()).stop();
                        });
                        hoverTimer.start();
                    }
                    @Override public void mouseExited(MouseEvent e) {
                        if (hoverTimer != null) hoverTimer.stop();
                        hoverTimer = new Timer(15, ev -> {
                            hoverAlpha = Math.max(0f, hoverAlpha - 0.1f);
                            repaint();
                            if (hoverAlpha <= 0f) ((Timer)ev.getSource()).stop();
                        });
                        hoverTimer.start();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                RoundRectangle2D.Float rr = new RoundRectangle2D.Float(0, 0, w, h, 12, 12);

                // Base fill
                GradientPaint gp = new GradientPaint(0, 0, baseColor, 0, h, 
                    blend(baseColor, Color.BLACK, 0.25f));
                g2.setPaint(gp);
                g2.fill(rr);

                // Hover overlay
                if (hoverAlpha > 0) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hoverAlpha * 0.3f));
                    g2.setColor(Color.WHITE);
                    g2.fill(rr);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                }

                // Border glow
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 160));
                g2.draw(rr);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    /**
     * Buat field teks modern dengan border animated focus.
     */
    public static JTextField createTextField() {
        JTextField field = new JTextField() {
            private Timer focusTimer;
            private float focusAlpha = 0f;

            {
                setBackground(BG_FIELD);
                setForeground(TEXT_PRIMARY);
                setCaretColor(ACCENT_BLUE);
                setFont(FONT_INPUT);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

                addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) {
                        animateFocus(true);
                    }
                    @Override public void focusLost(FocusEvent e) {
                        animateFocus(false);
                    }
                });
            }

            private void animateFocus(boolean gaining) {
                if (focusTimer != null) focusTimer.stop();
                focusTimer = new Timer(20, ev -> {
                    if (gaining) {
                        focusAlpha = Math.min(1f, focusAlpha + 0.15f);
                    } else {
                        focusAlpha = Math.max(0f, focusAlpha - 0.15f);
                    }
                    repaint();
                    if ((gaining && focusAlpha >= 1f) || (!gaining && focusAlpha <= 0f)) {
                        ((Timer)ev.getSource()).stop();
                    }
                });
                focusTimer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(1.5f));
                // Subtle border
                g2.setColor(BORDER_SUBTLE);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                // Focus glow
                if (focusAlpha > 0) {
                    g2.setColor(new Color(ACCENT_BLUE.getRed(), ACCENT_BLUE.getGreen(), ACCENT_BLUE.getBlue(), (int)(180 * focusAlpha)));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                }
                g2.dispose();
            }
        };
        return field;
    }

    /**
     * Buat password field modern.
     */
    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBackground(BG_FIELD);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT_BLUE);
        field.setFont(FONT_INPUT);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8, BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(8, ACCENT_BLUE),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(8, BORDER_SUBTLE),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
            }
        });
        return field;
    }

    /**
     * Membuat label dengan gaya.
     */
    public static JLabel createLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    /**
     * Buat ScrollPane dark modern.
     */
    public static JScrollPane createScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(new RoundedBorder(10, BORDER_SUBTLE));
        sp.getViewport().setBackground(BG_SURFACE);
        sp.setBackground(BG_SURFACE);
        styleScrollBar(sp.getVerticalScrollBar());
        styleScrollBar(sp.getHorizontalScrollBar());
        return sp;
    }

    public static void styleScrollBar(JScrollBar bar) {
        bar.setBackground(BG_SURFACE);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(70, 70, 110);
                trackColor = BG_SURFACE;
            }
            @Override protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }
            @Override protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }
            private JButton createZeroButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                return btn;
            }
            @Override public void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                g2.dispose();
            }
            @Override public void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
    }

    /**
     * Styel JTable agar sesuai tema dark modern.
     */
    public static void styleTable(JTable table) {
        table.setBackground(BG_SURFACE);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_SUBTLE);
        table.setFont(FONT_TABLE);
        table.setRowHeight(36);
        table.setSelectionBackground(new Color(99, 179, 237, 60));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setOpaque(true);

        table.getTableHeader().setBackground(BG_DARK);
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setFont(FONT_TABLE_H);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));
        table.getTableHeader().setReorderingAllowed(false);
    }

    /**
     * Panel dengan gradient background.
     */
    public static JPanel createGradientPanel(Color c1, Color c2) {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }

    /**
     * Panel "card" dengan sudut melengkung dan background BG_CARD.
     */
    public static JPanel createCard() {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                // subtle border
                g2.setColor(BORDER_SUBTLE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        return card;
    }

    /** Utility: campur dua warna */
    public static Color blend(Color c1, Color c2, float ratio) {
        float r = ratio, ir = 1f - r;
        return new Color(
            (int)(c1.getRed() * r + c2.getRed() * ir),
            (int)(c1.getGreen() * r + c2.getGreen() * ir),
            (int)(c1.getBlue() * r + c2.getBlue() * ir)
        );
    }

    /**
     * Border dengan sudut melengkung.
     */
    public static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;
        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2, radius/2, radius/2); }
        @Override public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(radius/2, radius/2, radius/2, radius/2);
            return insets;
        }
    }

    /**
     * Badge status berwarna.
     */
    public static JLabel createStatusBadge(String text) {
        Color bg;
        switch (text.toLowerCase()) {
            case "tersedia": bg = ACCENT_GREEN; break;
            case "dipinjam": bg = ACCENT_BLUE; break;
            case "menunggu": bg = ACCENT_YELLOW; break;
            case "ditolak":  bg = ACCENT_RED; break;
            case "dikembalikan": bg = ACCENT_TEAL; break;
            default: bg = TEXT_MUTED; break;
        }
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(bg);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setForeground(bg);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setOpaque(false);
        lbl.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return lbl;
    }
}
