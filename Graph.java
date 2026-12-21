import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Array;
import java.math.BigInteger;
import java.util.ArrayList;

public class Graph extends JFrame {
    Planet planet;
    // an array list holding the corresponding point of time and kinetic energy to plot
    ArrayList<Double> kineticEnergyList = new ArrayList<Double>();
    ArrayList<Double> timeList = new ArrayList<Double>();
    boolean timeInDays = false;
    int timeScale;
    // How many points are added to the graph per second
    int updatesPerSecond = 60;
    // Panel to draw graph on
    JPanel graphPanel = new JPanel();

    // constructor needs the planets to plot information about and the timescale for the graph. This will need to be updated if the time scale in the simulation is changed
    public Graph(Planet planetForGraph, int initialTimeScale){
        this.planet = planetForGraph;
        this.timeScale = initialTimeScale;
        this.setTitle("Kinetic Energy vs Time – " + planetForGraph.getName());
        this.setSize(800, 600);

        // make sure not to end program when window is closed
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setVisible(true);
        this.setBackground(Color.WHITE);
        GraphPanel graphPanel = new GraphPanel(this);
        this.add(graphPanel);

        // update a set number of times per second
        new Timer(1000 / updatesPerSecond, e -> graphPanel.repaint()).start();
    }

    protected void updatePoints() {
        double timeStep;
        double planetMass = planet.getMass().doubleValue();
        double kineticEnergy = (double) 1 /2 * planetMass * (planet.getVelocityX() * planet.getVelocityX() + planet.getVelocityY() * planet.getVelocityY());
        kineticEnergyList.add(kineticEnergy);

        if (timeList.isEmpty()) {
            timeStep = 0;
        }
        else {
            timeStep = ((double) timeScale / updatesPerSecond) + timeList.getLast();
        }

        if (timeStep / 86400 > 1 && !timeInDays) {
            // if the time step is greater than a day then express it in days
            timeStep = timeStep / 86400;
            timeInDays = true;
            // empty lists so it now starts in days
            timeList.clear();
            kineticEnergyList.clear();
        }
        timeList.add(timeStep);

        // limit number of points to save memory
        if (kineticEnergyList.size() > 1000){
            kineticEnergyList.removeFirst();
            timeList.removeFirst();
        }
    }

    protected ArrayList<Double> getTimeList() {
        return timeList;
    }

    protected ArrayList<Double> getKineticEnergyList() {
        return kineticEnergyList;
    }

    protected boolean getTimeInDays() { return timeInDays; }
}
