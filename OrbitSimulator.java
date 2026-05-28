import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.util.ArrayList;

public class OrbitSimulator extends JPanel implements ChangeListener {
    private static final double EARTH_MASS   = 5.972e24;
    private static final double EARTH_RADIUS = 6.371e6;

    private CelestialBody earth;
    private CelestialBody satellite;
    private Orbit orbit;

    private ArrayList<double[]> trail = new ArrayList<>();
    private static final int MAX_TRAIL = 80;

    private double timeScale = 60.0;  // simulated seconds per real second

    private JSlider semiMajorSlider, eccentricitySlider, speedSlider;
    private JLabel infoLabel;
    private DrawPanel drawPanel;

    public OrbitSimulator() {
        setLayout(new BorderLayout());

        earth     = new CelestialBody("Earth",     EARTH_MASS, 14, new Color(70, 130, 200));
        satellite = new CelestialBody("Satellite", 1000,        4, Color.WHITE);
        orbit     = new Orbit(2e7, 0.2, EARTH_MASS);

        drawPanel = new DrawPanel();
        add(drawPanel, BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);

        Timer timer = new Timer(16, e -> {
            orbit.update(timeScale * 0.016);
            trail.add(orbit.getCurrentPosition());
            if (trail.size() > MAX_TRAIL) trail.remove(0);
            updateInfo();
            drawPanel.repaint();
        });
        timer.start();
    }

    private JPanel buildControls() {
        JPanel panel = new JPanel(new GridLayout(4, 1));
        panel.setBackground(new Color(30, 30, 30));

        semiMajorSlider    = makeSlider(7, 50, 20,  "Semi-major axis a (millions of m)");
        eccentricitySlider = makeSlider(0, 90, 20,  "Eccentricity e (× 0.01)");
        speedSlider        = makeSlider(1, 500, 60, "Time scale (× real time)");

        infoLabel = new JLabel("...");
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        panel.add(semiMajorSlider);
        panel.add(eccentricitySlider);
        panel.add(speedSlider);
        panel.add(infoLabel);
        return panel;
    }

    private JSlider makeSlider(int min, int max, int val, String label) {
        JSlider s = new JSlider(min, max, val);
        s.setBackground(new Color(30, 30, 30));
        s.setForeground(Color.WHITE);
        s.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEmptyBorder(), label,
            0, 0, null, Color.WHITE));
        s.addChangeListener(this);
        return s;
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if (e.getSource() == semiMajorSlider) {
            orbit.setSemiMajorAxis(semiMajorSlider.getValue() * 1e6);
            trail.clear();
        } else if (e.getSource() == eccentricitySlider) {
            orbit.setEccentricity(eccentricitySlider.getValue() / 100.0);
            trail.clear();
        } else if (e.getSource() == speedSlider) {
            timeScale = speedSlider.getValue();
        }
    }

    private void updateInfo() {
        double periodMin = orbit.getPeriod() / 60.0;
        double speed     = orbit.getCurrentSpeed();
        double altKm     = (orbit.getCurrentDistance() - EARTH_RADIUS) / 1000.0;
        infoLabel.setText(String.format(
            "Period: %.1f min   |   Speed: %.0f m/s   |   Altitude: %.0f km",
            periodMin, speed, altKm));
    }

    // Inner class for the actual drawing area
    private class DrawPanel extends JPanel {
        public DrawPanel() { setBackground(Color.BLACK); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            // Auto-scale so the full orbit fits in view
            double maxDist = orbit.getSemiMajorAxis() * (1 + orbit.getEccentricity());
            double scale = Math.min(getWidth(), getHeight()) * 0.4 / maxDist;

            // Orbit path
            g2.setColor(new Color(80, 80, 130));
            double[][] path = orbit.getOrbitPath(200);
            for (int i = 0; i < path.length; i++) {
                int j = (i + 1) % path.length;
                g2.drawLine(cx + (int)(path[i][0] * scale), cy + (int)(path[i][1] * scale),
                            cx + (int)(path[j][0] * scale), cy + (int)(path[j][1] * scale));
            }

            // Trail (faded dots behind the satellite)
            for (int i = 0; i < trail.size(); i++) {
                int alpha = (int) (255.0 * i / trail.size());
                g2.setColor(new Color(255, 255, 255, alpha));
                double[] p = trail.get(i);
                int px = cx + (int)(p[0] * scale);
                int py = cy + (int)(p[1] * scale);
                g2.fillOval(px - 2, py - 2, 4, 4);
            }

            // Earth at the focus
            g2.setColor(earth.getColor());
            int er = (int) earth.getRadius();
            g2.fillOval(cx - er, cy - er, er * 2, er * 2);

            // Satellite
            double[] pos = orbit.getCurrentPosition();
            int sx = cx + (int)(pos[0] * scale);
            int sy = cy + (int)(pos[1] * scale);
            g2.setColor(satellite.getColor());
            int sr = (int) satellite.getRadius();
            g2.fillOval(sx - sr, sy - sr, sr * 2, sr * 2);

            // Radius vector (Earth → satellite)
            g2.setColor(new Color(220, 220, 100, 110));
            g2.drawLine(cx, cy, sx, sy);

            // Header
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g2.drawString("Orbital Mechanics Sandbox", 12, 22);
            g2.drawString(String.format("a = %.2e m,  e = %.2f",
                                        orbit.getSemiMajorAxis(),
                                        orbit.getEccentricity()), 12, 40);
        }
    }
}