import java.awt.Graphics;
import java.awt.Color;

// this class is a data packet projectile fired upward by the player
public class DataPacket {

    private int x, y, speed;
    private boolean active;
    private final int WIDTH = 8;
    private final int HEIGHT = 24;

    public DataPacket(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.speed = 8;
        this.active = true;
    }

    public void move() {
        y -= speed;
        if (y < 0) {
            active = false;
        }
    }

	public void draw(Graphics g) {
        if (active) {
            g.setColor(new Color(150, 220, 255));
            g.fillRect(x + 2, y, 4, HEIGHT);
            g.setColor(Color.WHITE);
            g.fillRect(x + 3, y + 4, 2, HEIGHT - 8);
        }
        
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight() {
        return HEIGHT;
    }


}
