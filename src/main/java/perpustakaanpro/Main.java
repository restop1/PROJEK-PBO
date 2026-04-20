package perpustakaanpro;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        UITheme.applyLookAndFeel();
        new UserDAO().migratePlaintextPasswords();
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
