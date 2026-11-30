import java.awt.Graphics;
import java.awt.Color;


public class Virus {

    private int x, y, speed;
    private boolean alive;
    private final int WIDTH = 44;
    private final int HEIGHT = 32;

    public Virus(int startX, int startY) {
        x = startX;
        y = startY;
        speed = 2;
        alive = true;
    }

    public void move() {
        x += speed;
    }

    public void reverseDirection() {
        speed = -speed;
        y += 15;
    }

    public GlitchBomb dropBomb() {
        if (Math.random() < 0.005) {
            return new GlitchBomb(x + WIDTH / 2, y + HEIGHT);
        }
        return null;
    }

	public void draw(Graphics g) {
        if (alive) {
            g.setColor(new Color(255, 60, 60));
            g.fillRect(x + 6, y + 4, WIDTH - 12, HEIGHT - 8);

            g.setColor(Color.YELLOW);
            g.fillRect(x + 10, y + 10, 6, 6);
            g.fillRect(x + 28, y + 10, 6, 6);
        }
        
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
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