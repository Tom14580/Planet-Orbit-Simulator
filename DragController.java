import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DragController extends MouseAdapter {
    // stores the SimulationPanel for the simulation
    private SimulationPanel panel;
    private Planet selectedPlanet;
    // used to tell if user is dragging arrow or planet
    private boolean draggingArrow = false;
    // offset variable hold the difference in coordinates between planets center location and mouse location
    private int offsetX;
    private int offsetY;
    // starts as paused
    private static boolean isPaused = true;
    private int maxArrowLength = 200;

    // when instantiated, the listeners will be added to the given SimulationPanel
    public DragController(SimulationPanel panel) {
        this.panel = panel;
        panel.addMouseListener(this);
        panel.addMouseMotionListener(this);
    }

    // I’m overriding this method from the MouseAdapter class to modify it for my use case
    public void mousePressed(MouseEvent e){
            // ignore mouse pressed event if game isn’t paused
            if (!isPaused) {
                return;
            }

            for (Planet planet : SimulationPanel.getSimulationPlanets()){
                // first checks if user pressed the arrow tip
                float scale = 0.001f;
                double arrowX = planet.getStartingX() + planet.getVelocityX() * scale;
                double arrowY = planet.getStartingY() + planet.getVelocityY() * scale;

                // calculates distance from mouse to arrow to work out if user pressed arrow
                if ((Math.sqrt(e.getX() - arrowX) * (e.getX() - arrowX)) + (e.getY() - arrowY) * (e.getY() - arrowY) < 500){
                    selectedPlanet = planet;
                    draggingArrow = true;
                    break;
                }

                // if arrow wasn’t pressed, check if planet was pressed
                // I will design the contains method next which will check if 2 given coordinates are within a planets area. This will be in the Planet class
                if (planet.contains(e.getX(), e.getY())) {
                    selectedPlanet = planet;
                    offsetX = e.getX() - (int)planet.getStartingX();
                    offsetY = e.getY() - (int)planet.getStartingY();
                    break;
                }
            }

    }

    public void mouseDragged(MouseEvent e){
        if (selectedPlanet == null || !isPaused){ return; }

        if (draggingArrow){
            // finds new distance from arrow to planet (velocity magnitude)
            float dx = e.getX() - selectedPlanet.getStartingX();
            float dy = e.getY() - selectedPlanet.getStartingY();
            // calculate velocity magnitude
            float length = (float) Math.sqrt(dx * dx + dy * dy);
            // if length is over max length then cap length to max length
            if (length > maxArrowLength){
                dx *= maxArrowLength / length;
                dy *= maxArrowLength / length;
                length *= maxArrowLength;
            }
            float scale = 0.001f;
            // re-calculates planets velocity based on new arrow length
            selectedPlanet.setVelocityX(dx / scale);
            selectedPlanet.setVelocityY(dy / scale);
        }
        else {
            selectedPlanet.setStartingX(e.getX() - offsetX);
            selectedPlanet.setStartingY(e.getY() - offsetY);
        }
        panel.repaint();
    }

    public void mouseReleased(MouseEvent e){
        selectedPlanet = null;
        draggingArrow = false;
    }

    public void changePaused() {
        isPaused = !isPaused;
    }

    public static boolean getIsPaused() {
        return isPaused;
    }
}
