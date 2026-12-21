import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedList;

public class SimulationPanel extends JPanel {
    int width = 950;
    int height = 500;
    int xCoord = 0;
    int yCoord = 0;
    BigInteger SCALE = new BigInteger("5000000000");
    BigDecimal GRAVITATIONALCONSTANT = new BigDecimal("0.0000000000667");
    int FPS = 60;
    int timeScale = 1;
    // created to allow square roots from static context
    static MathContext mc = new MathContext(10, RoundingMode.HALF_UP);

    static ArrayList<Planet> simulationPlanets = new ArrayList<Planet>();

    public SimulationPanel(){
        this.setBounds(xCoord, yCoord, width, height);
        this.setBackground(new Color(0, 0, 0));
    }

    public static ArrayList<Planet> getSimulationPlanets() {
        return simulationPlanets;
    }

    public static void addSimulationPlanets(Planet newPlanet) {
        simulationPlanets.add(newPlanet);
        BottomMenu.updateDropDownMenu(simulationPlanets);
    }

    public static void removeSimulationPlanets(String planetName) {
        Planet planetToRemove = simulationPlanets.stream().filter(planet -> planet.name.equals(planetName)).findFirst().get();
        simulationPlanets.remove(planetToRemove);
        BottomMenu.updateDropDownMenu(simulationPlanets);
    }

    public void paintComponent(Graphics g) {
        // clears the old background
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        // antialiasing makes circles look smoother
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ArrayList<Planet> planetsToRemove = new ArrayList<Planet>();
        ArrayList<Planet> collisionPlanetsToRemove = new ArrayList<Planet>();
        ArrayList<Explosion> explosions = new ArrayList<Explosion>();
        ArrayList<Explosion> explosionsToRemove = new ArrayList<Explosion>();

        for (Planet planet : simulationPlanets) {
            g2d.setColor(mapColour(planet.colour));
            BigInteger scaledRadius = planet.getRadius().divide(SCALE);
            int scaledRadiusInt = scaledRadius.intValue();
            if (DragController.getIsPaused()) {
                float velocityScale = 0.001f;
                float endX = planet.getStartingX() + planet.getVelocityX() * velocityScale;
                float endY = planet.getStartingY() + planet.getVelocityY() * velocityScale;
                drawArrow(g2d, (int)planet.getStartingX(), (int)planet.getStartingY(), (int)endX, (int)endY, true);
            }
            else {
                collisionPlanetsToRemove = checkCollisions(planet, simulationPlanets, g2d);
                BigDecimal[] forceArray = calculateForces(planet, simulationPlanets);
                calculateVelocity(planet, forceArray[0], forceArray[1]);
                calculatePosition(planet);
                planet.updateTrail();
                drawTrail(g2d, planet);
                drawForceArrow(g2d, planet, forceArray[0], forceArray[1]);
                float xDistanceFromCenter = planet.getStartingX() - (float)(width / 2);
                float yDistanceFromCenter = planet.getStartingY() - (float)(height / 2);
                double distanceFromCenter = Math.sqrt(xDistanceFromCenter * xDistanceFromCenter + yDistanceFromCenter * yDistanceFromCenter);
                if (distanceFromCenter > 1200) {
                    planetsToRemove.add(planet);
                }
                double planetVelocity = Math.sqrt(planet.getVelocityX() * planet.getVelocityX() + planet.getVelocityY() + planet.getVelocityY());
                BigDecimal centripetalForce = (forceArray[0].multiply(forceArray[0]).add(forceArray[1].multiply(forceArray[1]))).sqrt(mc);
                BottomMenu.updateLabels(planet.getName(), planet.getMass(), planet.getRadius(), planetVelocity, centripetalForce, (int)planet.getStartingX(), (int)planet.getStartingY());
            }
            g2d.fillOval((int)planet.getStartingX() - scaledRadiusInt, (int)planet.getStartingY() - scaledRadiusInt, scaledRadiusInt * 2, scaledRadiusInt * 2);
        }
        for (Planet planet : planetsToRemove) {
            removeSimulationPlanets(planet.getName());
        }
        try {
            explosions = handleCollisions(collisionPlanetsToRemove);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            throw new RuntimeException(e);
        }

        for (Explosion explosion : explosions) {
            // removes from explosions if displayed for over 5 seconds
            if (explosion.isExpired()) {
                explosionsToRemove.add(explosion);
            // draws explosions to the SimulationPanel
            } else {
                g2d.drawImage(explosion.image, explosion.x - 10, explosion.y - 10, 20, 20, null);
            }
        }

        for (Explosion explosion : explosionsToRemove) {
            // removes the explosions from the explosions array list
            explosions.remove(explosion);
        }
    }

    private void drawArrow(Graphics2D g2d, int startX, int startY, int endX, int endY, boolean isGreen) {
        Color oldColor = g2d.getColor();
        if (isGreen) {
            g2d.setColor(Color.GREEN);
        }
        g2d.drawLine(startX, startY, endX, endY);
        double dx = endX - startX;
        double dy = endY - startY;
        // calculates the angle the head of the arrow should face
        double angle = Math.atan2(dy, dx);
        // dimensions of arrow head
        int length = 10;
        int width = 5;
        // each arrow head should be 30 degrees (PI / 6 radians) away from the main arrow body to make an arrow head shape
        int xArrow1 = (int) (endX - length * Math.cos(angle - Math.PI / 6));
        int yArrow1 = (int) (endY - length * Math.sin(angle - Math.PI / 6));
        int xArrow2 = (int) (endX - length * Math.cos(angle + Math.PI / 6));
        int yArrow2 = (int) (endY - length * Math.sin(angle + Math.PI / 6));

        g2d.drawLine(endX, endY, xArrow1, yArrow1);
        g2d.drawLine(endX, endY, xArrow2, yArrow2);
        if (isGreen) {
            g2d.setColor(oldColor);
        }
    }

    private Color mapColour(String colour) {
        switch (colour) {
            case "Red": return Color.RED;
            case "Blue": return Color.BLUE;
            case "Green": return Color.GREEN;
            case "Yellow": return Color.YELLOW;
            case "Orange": return Color.ORANGE;
            case "White": return Color.WHITE;
            default: return Color.GRAY;
        }
    }

    private BigDecimal[] calculateForces(Planet planet, ArrayList<Planet> simulationPlanets) {
        // Holds the force between 2 planets
        BigDecimal force;

        // Holds the sum of all individual forces acting on that planet
        BigDecimal totalForceX = new BigDecimal("0");
        BigDecimal totalForceY = new BigDecimal("0");

        for (Planet currentPlanet : simulationPlanets) {
            if (currentPlanet != planet) {
                // Calculates the x and y distances between the 2 planets then uses this to calculate the radius between the 2 planets
                float dx = planet.getStartingX() - currentPlanet.getStartingX();
                float dy = planet.getStartingY() - currentPlanet.getStartingY();
                // Converts to required data types
                BigDecimal radius = (new BigDecimal(String.valueOf(Math.sqrt((dx * dx) + (dy * dy)))).multiply(new BigDecimal(SCALE)));
                BigDecimal radiusSquared = radius.multiply(radius);
                BigInteger massMass = planet.getMass().multiply(currentPlanet.getMass());
                BigDecimal GmassMass = new BigDecimal(String.valueOf(massMass)).multiply(GRAVITATIONALCONSTANT);
                BigDecimal GmassMassDivRadiusSquared = GmassMass.divide(radiusSquared, 5, RoundingMode.HALF_UP);
                // calculates the force between the 2 planets
                force = new BigDecimal("-1").multiply(GmassMassDivRadiusSquared);

                // Uses the unit vectors of the forces x and y direction to split the force into its x and y components
                BigDecimal unitX = (new BigDecimal(String.valueOf(new BigDecimal(dx).multiply(new BigDecimal(SCALE)))).divide(radius, 5, RoundingMode.HALF_UP));
                BigDecimal unitY = (new BigDecimal(String.valueOf(new BigDecimal(dy).multiply(new BigDecimal(SCALE)))).divide(radius, 5, RoundingMode.HALF_UP));
                totalForceX = totalForceX.add(unitX.multiply(force));
                totalForceY = totalForceY.add(unitY.multiply(force));
            }
        }

        // the function can now return an array holding the forces x and y components to pass into the velocity calculation function
        return new BigDecimal[]{totalForceX, totalForceY};
    }

    public void calculateVelocity(Planet planet, BigDecimal forceX, BigDecimal forceY) {
        // calculates the change in time for this step
        BigDecimal timeStep = new BigDecimal(String.valueOf((float) timeScale / FPS));

        // calculates the planets x and y acceleration
        BigDecimal accelerationX = forceX.divide(new BigDecimal(planet.getMass()), 5, RoundingMode.HALF_UP);
        BigDecimal accelerationY = forceY.divide(new BigDecimal(planet.getMass()), 5, RoundingMode.HALF_UP);

        // uses the planets acceleration to calculate its x and y velocity
        float velocityX = accelerationX.multiply(timeStep).floatValue();
        float velocityY = accelerationY.multiply(timeStep).floatValue();

        // updates the planets x and y velocity by adding its change in velocity to its current velocity
        planet.setVelocityX(planet.getVelocityX() + velocityX);
        planet.setVelocityY(planet.getVelocityY() + velocityY);

    }

    public void calculatePosition(Planet planet) {
        // calculates the change in time for this step
        float timeStep = (float) timeScale / FPS;

        // uses the planets x and y velocity to calculate its change in x and y position
        float changeX = planet.getVelocityX() * timeStep;
        float changeY = planet.getVelocityY() * timeStep;

        BigDecimal changeXBigDecimal = new BigDecimal(String.valueOf(changeX));
        BigDecimal changeYBigDecimal = new BigDecimal(String.valueOf(changeY));

        BigDecimal changeXBigDecimalScaled = changeXBigDecimal.divide(new BigDecimal(SCALE), 5, RoundingMode.HALF_UP);
        BigDecimal changeYBigDecimalScaled = changeYBigDecimal.divide(new BigDecimal(SCALE), 5, RoundingMode.HALF_UP);

        // adds the planets change in x and y to its current x and y positions

        BigDecimal newXBigDecimal = changeXBigDecimalScaled.add(new BigDecimal(String.valueOf(planet.getStartingX())));
        BigDecimal newYBigDecimal = changeYBigDecimalScaled.add(new BigDecimal(String.valueOf(planet.getStartingY())));

        planet.setStartingX(newXBigDecimal.floatValue());
        planet.setStartingY(newYBigDecimal.floatValue());
    }

    private void drawTrail(Graphics g, Planet planet) {
        boolean trailOn = BottomMenu.getTrailOn();
        if (trailOn) {
            LinkedList<Point> trail = planet.getTrail();
            // holds the previous point (starting coordinates of line)
            Point prev = null;
            for (Point p : trail) {
                if (prev != null) {
                    g.drawLine(prev.x, prev.y, p.x, p.y);
                }
                prev = p;
            }
        }
    }

    private void drawForceArrow(Graphics2D g, Planet planet, BigDecimal forceX, BigDecimal forceY) {
        if (BottomMenu.getForceArrowsOn()){
            // doubles are easier to work with than BigDecimals
            double forceXDouble = forceX.doubleValue();
            double forceYDouble = forceY.doubleValue();
            double forceMagnitude = Math.sqrt(forceXDouble * forceXDouble + forceYDouble * forceYDouble);

            // Make sure not to log 0
            if (forceMagnitude == 0) {
                forceMagnitude = 1;
            }

            // take the natural log of the magnitude to scale it
            double scaledMagnitude = Math.log(forceMagnitude);

            // Find unit vectors of x and y forces
            double unitX = forceXDouble / forceMagnitude;
            double unitY = forceYDouble / forceMagnitude;

            // arrow starts at planets coordinates
            int startX = (int)planet.getStartingX();
            int startY = (int)planet.getStartingY();
            // multiply the unit vectors by the scaled magnitude to split back into x and y forces
            int endX = startX + (int)(unitX * scaledMagnitude);
            int endY = startY + (int)(unitY * scaledMagnitude);
            // function I wrote to draw velocity arrows
            drawArrow(g, startX, startY, endX, endY, false);
        }
    }

    private ArrayList<Planet> checkCollisions(Planet planet, ArrayList<Planet> planets, Graphics2D g){
        // scale used to covert between distance and pixel radius values
        double scale = 5E9;

        // I can’t remove planets from simulationPlanets while iterating though it so I will add then to this array then remove them all after iterating
        ArrayList<Planet> planetsToRemove = new ArrayList<Planet>();

        // checks for collisions between the given planet and every other planet
        for (Planet p : planets) {
            if (!(planet.equals(p))) {
                // find absolute value (positive value) of x and y distances between planets
                float distanceX = Math.abs(p.getStartingX() - planet.getStartingX());
                float distanceY = Math.abs(p.getStartingY() - planet.getStartingY());
                // finds distance between planets
                double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY);
                // gets the radius of both the planets and scales it to pixel values
                double radius1 = p.getRadius().doubleValue() / scale;
                double radius2 = planet.getRadius().doubleValue() / scale;

                // if the distance between the 2 planets is less than or equal to their radii then they have collided
                if (distance <= radius1 || distance <= radius2) {
                    planetsToRemove.add(p);
                    planetsToRemove.add(planet);
                }
            }
        }

        return planetsToRemove;
    }

    private ArrayList<Explosion> handleCollisions(ArrayList<Planet> planetsToRemove) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        // setup explosion sound
        AudioInputStream explosionAudioInputStream = AudioSystem.getAudioInputStream(new File("Sounds/explosion.wav").getAbsoluteFile());
        Clip explosion = AudioSystem.getClip();
        explosion.open(explosionAudioInputStream);

        // list of explosions to display
        ArrayList<Explosion> explosions = new ArrayList<Explosion>();

        int count = 0;
        for (Planet p : planetsToRemove) {
            count++;
            removeSimulationPlanets(p.getName());
            // only play sounds and animation for every other planet (1 per collision)
            if (count % 2 == 1) {
                int x = (int)p.getStartingX();
                int y = (int)p.getStartingY();
                // gets the explosion image
                Image explosionImage = ImageIO.read(new File("Images/explosion.png"));
                explosion.start();
                explosions.add(new Explosion(x, y, explosionImage));
            }

        }
        return explosions;
    }

    public void changeTimeScale(int newTimeScale) {
        timeScale = newTimeScale;
    }

    public int getTimeScale() {
        return timeScale;
    }
}
