import java.awt.*;

public class Explosion {
    int x;
    int y;
    long startTime;
    // 5 seconds
    long duration = 5000;
    Image image;

    public Explosion(int x, int y, Image img) {
        this.x = x;
        this.y = y;
        this.image = img;
        this.startTime = System.currentTimeMillis();
    }

    public boolean isExpired() {
        // Determines if the explosion image has been displaying for more than 5 seconds
        return System.currentTimeMillis() - startTime > duration;
    }
}
