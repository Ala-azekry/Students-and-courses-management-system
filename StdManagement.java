
package stdmanagement;

import javax.swing.SwingUtilities;


public class StdManagement {

    public static void main(String[] args) {
        // Launch Swing application
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginGUI().setVisible(true);
            }
        });
    }
}
