import java.awt.Graphics;
import java.awt.Color;

// this class is a data packet projectile fired upward by the player
public class DataPacket {

    // instance variables for location, speed, and whether the packet is alive
    private int x, y, speed;
    private boolean active;
    private final int WIDTH = 8;
    private final int HEIGHT = 24;

    // initialization constructor, packet starts active at the spawn point
    public DataPacket(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.speed = 8;
        this.active = true;
    }

    // moves the packet up and deactivates it once it leaves the top of the screen
    public void move() {
        y -= speed;
        if (y < 0) {
            active = false;
        }
    }

    // draw the packet as a thin light blue streak with a white core
    public void draw(Graphics g) {
        if (active) {
            g.setColor(new Color(150, 220, 255));
            g.fillRect(x + 2, y, 4, HEIGHT);
            g.setColor(Color.WHITE);
            g.fillRect(x + 3, y + 4, 2, HEIGHT - 8);
        }
        
    }

    // method that returns this.active
    public boolean isActive() {
        return active;
    }

    // sets active to the value passed in, used when a packet hits something or leaves the screen
    public void setActive(boolean active) {
        this.active = active;
    }

    // method that returns this.x
    public int getX() {
        return x;
    }

    // method that returns this.y
    public int getY() {
        return y;
    }

    // method that returns WIDTH
    public int getWidth() {
        return WIDTH;
    }

    // method that returns HEIGHT
    public int getHeight() {
        return HEIGHT;
    }


}
