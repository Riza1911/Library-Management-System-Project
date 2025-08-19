
// Main.java
import javax.swing.SwingUtilities;

import UI.RoleSelectionUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoleSelectionUI());
    }
}
