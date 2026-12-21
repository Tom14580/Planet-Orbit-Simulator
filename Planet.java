import java.awt.*;
import java.math.BigInteger;
import java.util.LinkedList;

public class Planet {
    String name;
    float startingX;
    float startingY;
    BigInteger mass;
    BigInteger radius;
    String colour;
    float velocityX;
    float velocityY;
    private LinkedList<Point> trail = new LinkedList<Point>();
    private int maxTrailLength = 200;

    public Planet(String name, int startingX, int startingY, BigInteger mass, BigInteger radius, String colour, float velocityX, float velocityY) {
        this.name = name;
        this.startingX = startingX;
        this.startingY = startingY;
        this.mass = mass;
        this.radius = radius;
        this.colour = colour;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
    }

    public float getStartingX() {
        return this.startingX;
    }

    public float getStartingY() {
        return this.startingY;
    }

    public BigInteger getRadius() {
        return this.radius;
    }

    public boolean contains(int x, int y){
        // first needs to convert radius from real values to pixel values
        BigInteger SCALE = new BigInteger("5000000000");
        BigInteger scaledRadius = this.radius.divide(SCALE);
        int scaledRadiusInt = scaledRadius.intValue();
        int xDifference = x - (int)this.startingX;
        int yDifference = y - (int)this.startingY;
        // using Pythagoras to calculate if the x and y values are within the planets radius
        return (xDifference * xDifference) + (yDifference * yDifference) <= (scaledRadiusInt * scaledRadiusInt);
    }

    public void setStartingX(float startingX) {
        this.startingX = startingX;
    }

    public void setStartingY(float startingY) {
        this.startingY = startingY;
    }

    public void setVelocityX(float velocityX) {
        this.velocityX = velocityX;
    }

    public void setVelocityY(float velocityY) {
        this.velocityY = velocityY;
    }

    public float getVelocityX() {
        return this.velocityX;
    }

    public float getVelocityY() {
        return this.velocityY;
    }

    public BigInteger getMass() {
        return this.mass;
    }

    public String getName() {
        return this.name;
    }

    // adds the planets current position to the trail
    // removes the first (back most) Point if the max trail length is reached
    public void updateTrail() {
        trail.add(new Point((int)startingX, (int)startingY));
        // make sure trail doesn't exceed its maximum length
        if (trail.size() > maxTrailLength) {
            trail.removeFirst();
        }
    }

    public LinkedList<Point> getTrail() {
        return trail;
    }
}
