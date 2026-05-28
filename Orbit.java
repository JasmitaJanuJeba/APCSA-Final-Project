public class Orbit {
    public static final double G = 6.674e-11;  // gravitational constant

    private double semiMajorAxis;   // a, meters
    private double eccentricity;    // e, 0 = circle, <1 = ellipse
    private double centralMass;     // kg
    private double meanAnomaly;     // current angular progress (radians)

    public Orbit(double semiMajorAxis, double eccentricity, double centralMass) {
        this.semiMajorAxis = semiMajorAxis;
        this.eccentricity = eccentricity;
        this.centralMass = centralMass;
        this.meanAnomaly = 0;
    }

    // Kepler's Third Law: T = 2π √(a³ / GM)
    public double getPeriod() {
        return 2 * Math.PI * Math.sqrt(Math.pow(semiMajorAxis, 3) / (G * centralMass));
    }

    // Advance simulation by dt seconds
    public void update(double dt) {
        double meanMotion = 2 * Math.PI / getPeriod();
        meanAnomaly = (meanAnomaly + meanMotion * dt) % (2 * Math.PI);
    }

    // Solve Kepler's equation M = E - e·sin(E) for E (Newton's method)
    private double solveKepler(double M) {
        double E = M;  // initial guess
        for (int i = 0; i < 10; i++) {
            E = E - (E - eccentricity * Math.sin(E) - M)
                  / (1 - eccentricity * Math.cos(E));
        }
        return E;
    }

    // Returns {x, y} relative to the central body (which is at the focus)
    public double[] getCurrentPosition() {
        double E = solveKepler(meanAnomaly);
        double trueAnomaly = 2 * Math.atan2(
            Math.sqrt(1 + eccentricity) * Math.sin(E / 2),
            Math.sqrt(1 - eccentricity) * Math.cos(E / 2));
        double r = semiMajorAxis * (1 - eccentricity * Math.cos(E));
        return new double[] { r * Math.cos(trueAnomaly), r * Math.sin(trueAnomaly) };
    }

    // Vis-viva equation: v² = GM(2/r - 1/a)
    public double getCurrentSpeed() {
        double r = getCurrentDistance();
        return Math.sqrt(G * centralMass * (2.0 / r - 1.0 / semiMajorAxis));
    }

    public double getCurrentDistance() {
        double[] p = getCurrentPosition();
        return Math.sqrt(p[0] * p[0] + p[1] * p[1]);
    }

    // Sample N points around the full orbit for drawing the path
    public double[][] getOrbitPath(int numPoints) {
        double[][] path = new double[numPoints][2];
        for (int i = 0; i < numPoints; i++) {
            double M = (2 * Math.PI * i) / numPoints;
            double E = solveKepler(M);
            double trueAnomaly = 2 * Math.atan2(
                Math.sqrt(1 + eccentricity) * Math.sin(E / 2),
                Math.sqrt(1 - eccentricity) * Math.cos(E / 2));
            double r = semiMajorAxis * (1 - eccentricity * Math.cos(E));
            path[i][0] = r * Math.cos(trueAnomaly);
            path[i][1] = r * Math.sin(trueAnomaly);
        }
        return path;
    }

    public double getSemiMajorAxis() { return semiMajorAxis; }
    public double getEccentricity()  { return eccentricity; }
    public void setSemiMajorAxis(double a) { this.semiMajorAxis = a; }
    public void setEccentricity(double e)  { this.eccentricity = e; }
}