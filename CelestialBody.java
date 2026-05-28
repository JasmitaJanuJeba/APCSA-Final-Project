import java.awt.Color;

public class CelestialBody {
    private String name;
    private double mass;     // kg
    private double radius;   // visual radius in pixels (not physical)
    private Color color;

    public CelestialBody(String name, double mass, double radius, Color color) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.color = color;
    }

    public String getName()   { return name; }
    public double getMass()   { return mass; }
    public double getRadius() { return radius; }
    public Color  getColor()  { return color; }
}