import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Orbital Mechanics Sandbox");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 750);
            frame.add(new OrbitSimulator());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}