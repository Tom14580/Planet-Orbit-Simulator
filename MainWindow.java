import javax.swing.*;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.math.BigInteger;

public class MainWindow extends JFrame {

    int width = 1200;
    int height = 700;
    int FPS = 60;

    public MainWindow() {
        this.setSize(width, height);
        this.setTitle("Planet Orbit Simulator");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
        this.getContentPane().setBackground(new Color(144, 146, 144));
        this.setLayout(null);
        SimulationPanel panel = new SimulationPanel();
        DragController dragController = new DragController(panel);
        this.add(panel);
        this.add(new SideMenu(panel));
        this.add(new BottomMenu(panel, dragController));
        this.setVisible(true);

        int delay = 1000 / FPS;
        Timer timer = new Timer(delay, e -> {
            panel.repaint();
        });
        timer.start();
    }
}
