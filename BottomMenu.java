import javax.swing.*;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;

public class BottomMenu extends JPanel{
    int width = 1200;
    int height = 200;
    int xCoord = 0;
    int yCoord = 500;
    int borderThickness = 5;
    static boolean trailOn = false;
    static boolean forceArrowsOn = false;

    JButton playButton = new JButton("Play");
    JButton deleteButton = new JButton("Delete");
    JButton trailButton = new JButton("Trails: Off");
    JButton forceArrowButton = new JButton("Force Arrows: Off");

    JLabel dropDownLabel = new JLabel("Select Object");
    static final JComboBox<String> dropDownMenu = new JComboBox<String>();

    static JLabel massLabel = new JLabel("Mass (kg):");
    static JLabel radiusLabel = new JLabel("Radius (m):");
    static JLabel velocityLabel = new JLabel("Velocity (m/s):");
    static JLabel centripetalForceLabel = new JLabel("Centripetal Force (N):");
    static JLabel xLabel = new JLabel("X:");
    static JLabel yLabel = new JLabel("Y:");

    SimulationPanel panel;
    DragController dragController;

    JLabel timeScaleLabel = new JLabel("Time Scale: 1 second = 1 second");
    JSlider timeScaleSlider = new JSlider(JSlider.HORIZONTAL, 0, 365, 0);

    JButton kineticEnergyGraphButton = new JButton("KE Graph");

    public BottomMenu(SimulationPanel panel, DragController dragController){
        this.setBounds(xCoord, yCoord, width, height);
        this.setBackground(new Color(205, 205, 205));
        this.setBorder(BorderFactory.createLineBorder(new Color(144, 146, 144), borderThickness));
        this.setLayout(null);
        this.panel = panel;
        this.dragController = dragController;

        playButton.setBounds(850, borderThickness, 100, 50);
        dropDownLabel.setBounds(borderThickness, borderThickness, 100, 20);
        dropDownMenu.setBounds(borderThickness, borderThickness + 20, 100, 30);
        deleteButton.setBounds(borderThickness, borderThickness + 70, 100, 30);
        deleteButton.setBackground(Color.RED);

        massLabel.setBounds(borderThickness + 120, borderThickness + 10, 300, 20);
        radiusLabel.setBounds(borderThickness + 120, borderThickness + 30, 300, 20);
        velocityLabel.setBounds(borderThickness + 120, borderThickness + 50, 300, 20);
        centripetalForceLabel.setBounds(borderThickness + 120, borderThickness + 70, 300, 20);
        xLabel.setBounds(borderThickness + 120, borderThickness + 90, 300, 20);
        yLabel.setBounds(borderThickness + 120, borderThickness + 110, 300, 20);

        trailButton.setBounds(750, borderThickness, 100, 50);
        forceArrowButton.setBounds(600, borderThickness, 150, 50);

        timeScaleSlider.setBounds(borderThickness + 420, borderThickness + 90, 500, 50);
        timeScaleSlider.setPaintTrack(true);
        timeScaleSlider.setPaintTicks(true);
        timeScaleSlider.setPaintLabels(true);
        timeScaleSlider.setMajorTickSpacing(50);
        timeScaleSlider.setMinorTickSpacing(5);
        timeScaleLabel.setBounds(borderThickness + 420, borderThickness + 70, 250, 20);

        kineticEnergyGraphButton.setBounds(500, borderThickness, 100, 50);

        this.add(playButton);
        this.add(dropDownLabel);
        this.add(dropDownMenu);
        this.add(deleteButton);
        this.add(massLabel);
        this.add(radiusLabel);
        this.add(velocityLabel);
        this.add(centripetalForceLabel);
        this.add(xLabel);
        this.add(yLabel);
        this.add(trailButton);
        this.add(forceArrowButton);
        this.add(timeScaleSlider);
        this.add(timeScaleLabel);
        this.add(kineticEnergyGraphButton);

        playButton.addActionListener(e -> playButtonPressed());
        deleteButton.addActionListener(e -> deleteButtonPressed());
        trailButton.addActionListener(e -> trailButtonPressed());
        forceArrowButton.addActionListener(e -> forceArrowButtonPressed());
        timeScaleSlider.addChangeListener(e -> timeScaleSliderChanged());
        kineticEnergyGraphButton.addActionListener(e -> kineticEnergyGraphButtonPressed());
    }

    private void playButtonPressed(){
        if (playButton.getText().equals("Play")){
            playButton.setText("Pause");
        }
        else {
            playButton.setText("Play");
        }
        dragController.changePaused();
        panel.repaint();
    }

    public static void updateDropDownMenu(ArrayList<Planet> planetList){
        dropDownMenu.removeAllItems();
        for (Planet planet : planetList){
            dropDownMenu.addItem(planet.name);
        }
    }

    private void deleteButtonPressed(){
        if (SimulationPanel.getSimulationPlanets().size() <= 0) {
            return;
        }
        String planetName = dropDownMenu.getSelectedItem().toString();
        if (dropDownMenu.getItemCount() > 0) {
            SimulationPanel.removeSimulationPlanets(planetName);
            panel.repaint();
        }
    }

    public static void updateLabels(String planetName, BigInteger mass, BigInteger radius, double velocity, BigDecimal centripetalForce, int x, int y){
        if (dropDownMenu.getItemCount() > 0 && dropDownMenu.getSelectedItem().equals(planetName)){
            massLabel.setText("Mass (kg): " + mass.toString());
            radiusLabel.setText("Radius (m): " + radius.toString());
            velocityLabel.setText("Velocity (m/s): " + velocity);
            centripetalForceLabel.setText("Centripetal Force (N): " + centripetalForce.toString());
            xLabel.setText("X: " + x);
            yLabel.setText("Y: " + y);
        }
    }

    private void trailButtonPressed() {
        if (trailOn) {
            trailButton.setText("Trails: Off");
        }
        else {
            trailButton.setText("Trails: On");
        }
        trailOn = !trailOn;
    }

    public static boolean getTrailOn() {
        return trailOn;
    }

    private void forceArrowButtonPressed() {
        if (forceArrowsOn) {
            forceArrowButton.setText("Force Arrows: Off");
        }
        else {
            forceArrowButton.setText("Force Arrows: On");
        }
        forceArrowsOn = !forceArrowsOn;
    }

    public static boolean getForceArrowsOn() {
        return forceArrowsOn;
    }

    public void timeScaleSliderChanged(){
        String timeScaleText;
        if (timeScaleSlider.getValue() == 0) {
            timeScaleText = "1 second";
        }
        else if (timeScaleSlider.getValue() == 1) {
            timeScaleText = "1 day";
        }
        else {
            timeScaleText = timeScaleSlider.getValue() + " days";
        }
        timeScaleLabel.setText("Time Scale: 1 second = " + timeScaleText);

        int timeScale;

        if (timeScaleSlider.getValue() == 0) {
            timeScale = 1;
        }
        else {
            timeScale = timeScaleSlider.getValue() * 86400;
        }
        panel.changeTimeScale(timeScale);
    }

    private void kineticEnergyGraphButtonPressed() {
        Planet selectedPlanet = null;
        for (Planet planet : SimulationPanel.getSimulationPlanets()) {
            if (planet.getName().equals(dropDownMenu.getSelectedItem())) {
                selectedPlanet = planet;
            }
        }

        if (selectedPlanet != null) {
            Graph kineticEnergyGraph = new Graph(selectedPlanet, panel.getTimeScale());
        }
    }
}
