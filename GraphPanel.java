import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class GraphPanel extends JPanel {
    Graph graph;
    int width = 700;
    int height = 500;
    // coordinates of origin
    int prevX = 10;
    int prevY = 490;
    // coordinates of origin of graph
    int xZeroCoord = 50;
    int yZeroCoord = 490;
    // length of x and y lines on graph
    int xLineLength = 680;
    int yLineLength = 480;
    boolean paused = DragController.getIsPaused();

    public GraphPanel(Graph graph) {
        this.setLayout(null);
        this.setBounds(0, 0, width, height);
        this.graph = graph;
    }

    public int[] scaleCoordinates(double x, double y, double maxTime, double maxKineticEnergy) {
        // calculate scaled coordinates
        int xCoord;
        if (maxTime == 0) {
            xCoord = 10;
        } else {
            xCoord = (int)(xZeroCoord + ((x / maxTime) * xLineLength));
        }
        // subtract for y as going up the graph is negative
        int yCoord = (int)(yZeroCoord - ((y / maxKineticEnergy) * yLineLength));

        // return int array of scaled x and y coordinates
        return new int[]{xCoord, yCoord};
    }

    protected void paintComponent(Graphics g) {
        // clears the old background
        super.paintComponent(g);
        paused = DragController.getIsPaused();
        Graphics2D g2d = (Graphics2D) g;
        if (!paused) {
            graph.updatePoints();
        }
        // draw graph axis
        g.drawLine(50, 10, 50, 490);
        g.drawLine(50, 490, 740, 490);
        ArrayList<Double> timeList = graph.getTimeList();
        ArrayList<Double> kineticEnergyList = graph.getKineticEnergyList();

        Double maxTime = (timeList.isEmpty()) ? 0 : timeList.getLast();
        Double maxKineticEnergy = (kineticEnergyList.isEmpty()) ? 0 : kineticEnergyList.getFirst();
        // find max KE and time
        for (int i = 0; i < kineticEnergyList.size(); i++) {
            if (kineticEnergyList.get(i) > maxKineticEnergy) {
                maxKineticEnergy = kineticEnergyList.get(i);
            }
        }

        drawAxisLabels((Graphics2D) g, maxTime, maxKineticEnergy);

        if (graph.getTimeList().isEmpty() || graph.getKineticEnergyList().isEmpty()) {
            return;
        }

        int[] firstCoords = scaleCoordinates(graph.getTimeList().get(0), graph.getKineticEnergyList().get(0), maxTime, maxKineticEnergy);
        int prevX = firstCoords[0];
        int prevY = firstCoords[1];

        // make graph line green
        g.setColor(Color.green);
        for (int i = 0; i < graph.getKineticEnergyList().size(); i++) {
            int[] coords = scaleCoordinates(graph.getTimeList().get(i), graph.getKineticEnergyList().get(i), maxTime, maxKineticEnergy);
            // draw a line on the graph for each point
            g.drawLine(prevX, prevY, coords[0], coords[1]);
            prevX = coords[0];
            prevY = coords[1];
        }
    }

    private void drawAxisLabels(Graphics2D g2d, double maxTime, double maxEnergy) {
        // coordinates of the top of the y axis (for label title drawing)
        int yTop = yZeroCoord - yLineLength;

        // get timeInDays from Graph
        boolean timeInDays = graph.getTimeInDays();

        // colour and font of axis labels
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));

        // 10 labels per axis
        int numXTicks = 10;
        int numYTicks = 10;

        // draw labels for x axis
        for (int i = 0; i < numXTicks; i++) {
            int x = xZeroCoord + (i * xLineLength / numXTicks);
            int y = yZeroCoord;
            // Label mark is 6 high
            g2d.drawLine(x, y-3, x, y + 3);
            // calculate, round and draw label value
            Double timeLabel = (maxTime / numXTicks) * i;
            if (timeInDays) {
                timeLabel /= 86400;
            }
            g2d.drawString(String.format("%.1f", timeLabel), x - 10, y + 15);

        }

        // draw labels for y axis (basically the same as calculating x values but other way round)
        for (int i = 0; i < numYTicks; i++) {
            int y = yZeroCoord - (i * yLineLength / numYTicks);
            int x = xZeroCoord;
            g2d.drawLine(x - 3, y, x + 3, y);
            Double energyLabel = (maxEnergy / numYTicks) * i;
            // KE should be to 2 d.p for more accuracy
            g2d.drawString(String.format("%.2e", energyLabel), x - 45, y + 3);

        }

        // draw axis title labels
        String timeLabel = (timeInDays) ? "Time (d)" : "Time (s)";
        g2d.drawString(timeLabel, xZeroCoord + (xLineLength / 2) - 20, yZeroCoord + 35);
        g2d.drawString("Kinetic Energy (J)", xZeroCoord - 30, yTop);

    }
}
