import javax.swing.*;
import java.awt.Color;
import java.math.BigInteger;
import java.util.HashMap;
import static java.lang.Character.isDigit;

public class SideMenu extends JPanel {
    int width = 240;
    int height = 665;
    int xCoord = 950;
    int yCoord = 0;
    int borderThickness = 5;

    JLabel dropDownLabel = new JLabel("Select Object");
    String[] planetOptions = {"Custom", "Sun", "Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune"};
    final JComboBox<String> dropDownMenu = new JComboBox<String>(planetOptions);

    JLabel startingXLabel = new JLabel("Starting X (0 to 950)");
    JTextField startingXField = new JTextField();
    JLabel startingYLabel = new JLabel("Starting Y (0 to 500)");
    JTextField startingYField = new JTextField();

    JLabel massLabel = new JLabel("Mass (1e22 to 1e32kg)");
    JTextField massField = new JTextField();
    JLabel radiusLabel = new JLabel("Radius (1e10 to 5e11m)");
    JTextField radiusField = new JTextField();

    JButton addObjectButton = new JButton("Add Object");

    JLabel colourLabel = new JLabel("Colour");
    String[] colourOptions = {"Red", "Blue", "Green", "Yellow", "Orange", "White"};
    final JComboBox<String> colourDropDownMenu = new JComboBox<String>(colourOptions);

    SimulationPanel panel;

    // HashMap maps a planets name to a string array that holds the planets startingX, startingY, mass, colour, velocityX, velocityY in that order
    HashMap<String, String[]> planetAttributes = new HashMap<String, String[]>();

    public SideMenu(SimulationPanel panel) {
        this.setBounds(xCoord, yCoord, width, height);
        this.setBackground(new Color(205, 205, 205));
        this.setBorder(BorderFactory.createLineBorder(new Color(144, 146, 144), borderThickness));
        this.setLayout(null);
        this.panel = panel;

        // Sets bounds for Menu items
        dropDownLabel.setBounds(borderThickness, borderThickness, width - (borderThickness * 2), 20);
        dropDownMenu.setBounds(borderThickness, borderThickness + 20, width - (borderThickness * 2), 50);
        startingXLabel.setBounds(borderThickness, borderThickness + 100, width - (borderThickness * 2), 20);
        startingXField.setBounds(borderThickness, borderThickness + 120, width - (borderThickness * 2), 50);
        startingYLabel.setBounds(borderThickness, borderThickness + 170, width - (borderThickness * 2), 20);
        startingYField.setBounds(borderThickness, borderThickness + 190, width - (borderThickness * 2), 50);
        massLabel.setBounds(borderThickness, borderThickness +270, width - (borderThickness * 2), 20);
        massField.setBounds(borderThickness, borderThickness + 290, width - (borderThickness * 2), 50);
        radiusLabel.setBounds(borderThickness, borderThickness + 340, width - (borderThickness * 2), 20);
        radiusField.setBounds(borderThickness, borderThickness + 360, width - (borderThickness * 2), 50);
        colourLabel.setBounds(borderThickness, borderThickness + 420, width - (borderThickness * 2), 20);
        colourDropDownMenu.setBounds(borderThickness, borderThickness + 440, width - (borderThickness * 2), 50);
        addObjectButton.setBounds(borderThickness * 2, borderThickness + 550, width - (borderThickness * 4), 50);

        // Adds menu items to menu
        this.add(dropDownLabel);
        this.add(dropDownMenu);
        this.add(startingXLabel);
        this.add(startingXField);
        this.add(startingYLabel);
        this.add(startingYField);
        this.add(massLabel);
        this.add(massField);
        this.add(radiusLabel);
        this.add(radiusField);
        this.add(colourLabel);
        this.add(colourDropDownMenu);
        this.add(addObjectButton);

        addObjectButton.addActionListener(e -> addObjectButtonPressed());
        dropDownMenu.addActionListener(e -> planetDropDownMenuChange());

        planetAttributes.put("Sun", new String[] {"238", "125", "1989100000000000000000000000000", "Yellow", "0", "0"});
        planetAttributes.put("Mercury", new String[] {"250", "125", "328500000000000000000000", "White", "0", "-47360"});
        planetAttributes.put("Venus", new String[] {"260", "125", "4867000000000000000000000", "Yellow", "0", "-35020"});
        planetAttributes.put("Earth", new String[] {"268", "125", "5972000000000000000000000", "Green", "0", "-29780"});
        planetAttributes.put("Mars", new String[] {"284", "125", "641700000000000000000000", "Red", "0", "-24070"});
        planetAttributes.put("Jupiter", new String[] {"393", "125", "1898000000000000000000000000", "Orange", "0", "-13070"});
        planetAttributes.put("Saturn", new String[] {"524", "125", "568300000000000000000000000", "Yellow", "0", "-9680"});
        planetAttributes.put("Uranus", new String[] {"821", "125", "86810000000000000000000000", "Blue", "0", "-6800"});
        planetAttributes.put("Neptune", new String[] {"1132", "125", "102400000000000000000000000", "Blue", "0", "-5430"});
    }

    // Function runs when user presses add object button
    private void addObjectButtonPressed() {
        boolean invalidInput = false;

        int startingXInt = -1;
        // try block runs if user entered an integer
        try {
            startingXInt = Integer.parseInt(startingXField.getText());

            if (startingXInt < 0) {
                startingXInt = 0;
                startingXField.setText(String.valueOf(startingXInt));
            }
            else if (startingXInt > 950) {
                startingXInt = 950;
                startingXField.setText(String.valueOf(startingXInt));
            }
        // catch block runs if user didn't enter an integer
        } catch (Exception e) {
            invalidInput = true;
            startingXField.setText("Invalid Input");
        }

        int startingYInt = -1;
        // try block runs if user entered an integer
        try {
            startingYInt = Integer.parseInt(startingYField.getText());

            if (startingYInt < 0) {
                startingYInt = 0;
                startingYField.setText(String.valueOf(startingYInt));
            }
            else if (startingYInt > 500) {
                startingYInt = 500;
                startingYField.setText(String.valueOf(startingYInt));
            }
        // catch block runs if user didn't enter an integer
        } catch (Exception e) {
            invalidInput = true;
            startingYField.setText("Invalid Input");
        }

        BigInteger inputMassInt = new BigInteger("-1");
        // try block runs if user entered an integer
        try {
            // BigInteger data type allows for larger values than int and long
            inputMassInt = new BigInteger(massField.getText());

            // compareTo will return -1 if inputMassInt < 1E22
            // To convert 1E22 into a BigInteger it must first be converted to a string
            if (inputMassInt.compareTo(new BigInteger("10000000000000000000000")) < 0) {
                inputMassInt = new BigInteger("10000000000000000000000");
                massField.setText(String.valueOf(inputMassInt));
            }
            // compareTo will return 1 if inputMassInt > 1E32
            else if (inputMassInt.compareTo(new BigInteger("100000000000000000000000000000000")) > 0) {
                inputMassInt = new BigInteger("100000000000000000000000000000000");
                massField.setText(String.valueOf(inputMassInt));
            }
        // catch block runs if user didn't enter an integer
        } catch (Exception e) {
            invalidInput = true;
            massField.setText("Invalid Input");
        }

        BigInteger inputRadiusInt = new BigInteger("-1");;
        // try block runs if user entered an integer
        try {
            // BigInteger data type allows for larger values than int and long
            inputRadiusInt = new BigInteger(radiusField.getText());

            if (inputRadiusInt.compareTo(new BigInteger("10000000000")) < 0) {
                inputRadiusInt = new BigInteger("10000000000");
                radiusField.setText(String.valueOf(inputRadiusInt));
            }
            else if (inputRadiusInt.compareTo(new BigInteger("500000000000")) > 0) {
                inputRadiusInt = new BigInteger("500000000000");
                radiusField.setText(String.valueOf(inputRadiusInt));
            }
        // catch block runs if user didn't enter an integer
        } catch (Exception e) {
            invalidInput = true;
            radiusField.setText("Invalid Input");
        }

        String colourInput = colourDropDownMenu.getSelectedItem().toString();

        // Only runs if input is valid
        if (!invalidInput) {
            String planetName = dropDownMenu.getSelectedItem().toString();
            // initial value 0 so if it's the first planet then highest + 1 = 1
            int highestPlanetNumber = 0;

            // loops through existing planets looking for planets of same type
            for (int i = 0; i < SimulationPanel.getSimulationPlanets().size(); i++) {
                if (SimulationPanel.getSimulationPlanets().get(i).name.contains(planetName)) {
                    String planetNumber = "";
                    // loops through planet name looking for digits
                    for (int number = 0; number < SimulationPanel.getSimulationPlanets().get(i).name.length(); number++) {
                        if (isDigit(SimulationPanel.getSimulationPlanets().get(i).name.charAt(number))) {
                            // concatenates digits to create planets full number
                            planetNumber += SimulationPanel.getSimulationPlanets().get(i).name.charAt(number);
                        }
                    }
                    // compare current highest to planets number
                    if (Integer.parseInt(planetNumber) > highestPlanetNumber) {
                        highestPlanetNumber = Integer.parseInt(planetNumber);
                    }
                }
            }
            // Adds highest planet number to end of planet name
            planetName += String.valueOf(highestPlanetNumber + 1);
            float velocityX = 0.0f;
            float velocityY = -10000.0f;
            String selectedOption = dropDownMenu.getSelectedItem().toString();
            if (!selectedOption.equals("Custom")) {
                velocityY = Float.parseFloat(planetAttributes.get(selectedOption)[5]);
            }
            // Creates new planet class
            Planet newPlanet = new Planet(planetName, startingXInt, startingYInt, inputMassInt, inputRadiusInt, colourInput, velocityX, velocityY);
            // Adds the new planet to the existing planets array
            SimulationPanel.addSimulationPlanets(newPlanet);
            panel.repaint();
        }
    }

    private void planetDropDownMenuChange(){
        String selectedOption = dropDownMenu.getSelectedItem().toString();

        if (!selectedOption.equals("Custom")){
            massField.setEditable(false);
            colourDropDownMenu.setEnabled(false);
            startingXField.setText(planetAttributes.get(selectedOption)[0]);
            startingYField.setText(planetAttributes.get(selectedOption)[1]);
            massField.setText(planetAttributes.get(selectedOption)[2]);
            radiusField.setText("0");
            colourDropDownMenu.setSelectedItem(planetAttributes.get(selectedOption)[3]);
        }
        else {
            massField.setEditable(true);
            colourDropDownMenu.setEnabled(true);
            startingXField.setText("0");
            startingYField.setText("0");
            massField.setText("0");
            radiusField.setText("0");
            colourDropDownMenu.setSelectedItem("Red");
        }

    }
}
