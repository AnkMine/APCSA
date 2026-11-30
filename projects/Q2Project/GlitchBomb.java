import java.awt.Graphics;
import java.awt.Color;


public class GlitchBomb {

    private int x, y, speed;
    private boolean active;
    private final int SIZE = 22;

    public GlitchBomb(int startX, int startY) {
        x = startX;
        y = startY;
        speed = 4;
        active = true;
    }

    public void move(int screenHeight) {
        y += speed;
        if (y > screenHeight) { 
            active = false;
        }
    }


	public void draw(Graphics g) {
        if (active) {
            g.setColor(new Color(255, 30, 104));
            g.fillOval(x, y, SIZE, SIZE);
            g.setColor(Color.BLACK);
            g.drawRect(x + 5, y + 5, 12, 12);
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
        return SIZE;
    }

    public int getHeight() {
        return SIZE;
    }
}