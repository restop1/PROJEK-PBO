package perpustakaanpro;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class FormKelolaUser extends JPanel {

    private UserDAO userDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;
    private User selectedUser = null;
    private JButton btnSimpan;
    private JLabel lblMode;

    public FormKelolaUser() {
        this.userDAO = new UserDAO();

        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_SURFACE);
        
        // ── Title Bar ──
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

        JLabel lblTitle = new JLabel("Kelola Data Pengguna");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        titleBar.add(lblTitle, BorderLayout.WEST);

        lblMode = new JLabel("MODE: TAMBAH USER");
        lblMode.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMode.setForeground(UITheme.ACCENT_GREEN);
        lblMode.setBackground(new Color(72, 187, 120, 25));
        lblMode.setOpaque(true);
        lblMode.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        titleBar.add(lblMode, BorderLayout.EAST);
        
        root.add(titleBar, BorderLayout.NORTH);

        // ── Form Input (West) ──
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 10));
        formPanel.setPreferredSize(new Dimension(280, 0));

        txtUsername = UITheme.createTextField();
        txtPassword = UITheme.createPasswordField();
        cbRole = new JComboBox<>(new String[]{"user", "admin"});
        cbRole.setFont(UITheme.FONT_INPUT);
        cbRole.setBackground(UITheme.BG_FIELD);
        cbRole.setForeground(UITheme.TEXT_PRIMARY);
        
        addFormField(formPanel, "Username", txtUsername);
        addFormField(formPanel, "Password", txtPassword);
        
        JLabel lblRole = UITheme.createLabel("Role", UITheme.FONT_LABEL, UITheme.TEXT_SECONDARY);
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(lblRole);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        cbRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        formPanel.add(cbRole);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        btnSimpan = UITheme.createButton("✓ Simpan User Baru", UITheme.ACCENT_GREEN);
        btnSimpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnSimpan.addActionListener(e -> simpanData());
        formPanel.add(btnSimpan);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        JButton btnTambah = UITheme.createButton("➕ Tambah User Baru", UITheme.BG_FIELD);
        btnTambah.setForeground(UITheme.ACCENT_BLUE);
        btnTambah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnTambah.addActionListener(e -> clearForm());
        formPanel.add(btnTambah);

        root.add(formPanel, BorderLayout.WEST);

        // ── Table (Center) ──
        JPanel tablePanel = new JPanel(new BorderLayout(0,10));
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 24));

        tableModel = new DefaultTableModel(new String[]{"ID", "Username", "Role"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean isS, boolean hasF, int r, int c) {
                super.getTableCellRendererComponent(t, v, isS, hasF, r, c);
                if (isS) { setBackground(new Color(99, 179, 237, 55)); setForeground(UITheme.TEXT_PRIMARY); }
                else { setBackground(r % 2 == 0 ? UITheme.BG_SURFACE : UITheme.BG_CARD); setForeground(UITheme.TEXT_SECONDARY); }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if(c == 2) {
                    if("admin".equalsIgnoreCase(v.toString())) setForeground(UITheme.ACCENT_RED);
                    else setForeground(UITheme.ACCENT_TEAL);
                }
                return this;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    selectedUser = new User();
                    selectedUser.setId((int) tableModel.getValueAt(row, 0));
                    selectedUser.setUsername((String) tableModel.getValueAt(row, 1));
                    selectedUser.setRole((String) tableModel.getValueAt(row, 2));
                    
                    txtUsername.setText(selectedUser.getUsername());
                    txtPassword.setText("");
                    cbRole.setSelectedItem(selectedUser.getRole());
                    
                    btnSimpan.setText("💾 Update Data User");
                    btnSimpan.setBackground(UITheme.ACCENT_YELLOW);
                    lblMode.setText("MODE: EDIT USER (ID: " + selectedUser.getId() + ")");
                    lblMode.setForeground(UITheme.ACCENT_YELLOW);
                    lblMode.setBackground(new Color(236, 201, 75, 25));
                }
            }
        });

        tablePanel.add(UITheme.createScrollPane(table), BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);
        JButton btnHapus = UITheme.createButton("Hapus User", UITheme.ACCENT_RED);
        btnHapus.addActionListener(e -> hapusData());
        actionBar.add(btnHapus);
        
        tablePanel.add(actionBar, BorderLayout.SOUTH);

        root.add(tablePanel, BorderLayout.CENTER);

        add(root, BorderLayout.CENTER);
        loadData();
    }

    private void addFormField(JPanel panel, String labelText, JTextField field) {
        JLabel lbl = UITheme.createLabel(labelText, UITheme.FONT_LABEL, UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panel.add(field);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<User> list = userDAO.getAllUsers();
        for (User u : list) {
            tableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole()});
        }
    }

    private void clearForm() {
        selectedUser = null;
        txtUsername.setText("");
        txtPassword.setText("");
        cbRole.setSelectedIndex(0);
        table.clearSelection();
        
        btnSimpan.setText("✓ Simpan User Baru");
        btnSimpan.setBackground(UITheme.ACCENT_GREEN);
        lblMode.setText("MODE: TAMBAH USER");
        lblMode.setForeground(UITheme.ACCENT_GREEN);
        lblMode.setBackground(new Color(72, 187, 120, 25));
    }

    private void simpanData() {
        String username = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        String role = cbRole.getSelectedItem().toString();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username tidak boleh kosong!");
            return;
        }

        if (selectedUser == null) {
            if (pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password tidak boleh kosong untuk user baru!");
                return;
            }
            User u = new User();
            u.setUsername(username);
            u.setPassword(PasswordUtil.hashPassword(pass));
            u.setRole(role);
            if (userDAO.tambahUser(u)) {
                JOptionPane.showMessageDialog(this, "User berhasil ditambahkan!");
                clearForm();
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambah user!");
            }
        } else {
            // Edit user
            selectedUser.setUsername(username);
            
            // Jika password tidak diisi, abaikan (update pakai hash dari db saat memuat data).
            // Kalau diisi, hash password barunya
            if(!pass.isEmpty()){
                selectedUser.setPassword(PasswordUtil.hashPassword(pass));
            }
            selectedUser.setRole(role);
            if (userDAO.updateUser(selectedUser)) {
                JOptionPane.showMessageDialog(this, "User berhasil diubah!");
                clearForm();
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mengubah user!");
            }
        }
    }

    private void hapusData() {
        if (selectedUser != null) {
            if (selectedUser.getUsername().equals("admin") || selectedUser.getId() == 1) {
                JOptionPane.showMessageDialog(this, "User admin utama tidak dapat dihapus!");
                return;
            }
            int conf = JOptionPane.showConfirmDialog(this, "Yakin hapus user ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                if (userDAO.hapusUser(selectedUser.getId())) {
                    JOptionPane.showMessageDialog(this, "Berhasil dihapus!");
                    clearForm();
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal dihapus!");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Pilih tabel user terlebih dahulu!");
        }
    }
}
