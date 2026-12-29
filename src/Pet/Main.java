package Pet;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame();
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(false);
            window.setTitle("Blub");

            PetService petService = new MockPetService();
            PetPagePanel petPage = new PetPagePanel(petService);
            window.add(petPage);
            window.pack();

            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}
