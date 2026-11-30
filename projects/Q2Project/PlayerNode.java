import java.awt.Graphics;
import java.awt.Color;

public class PlayerNode {

    private int x, y, speed;
    private final int WIDTH = 60;
    private final int HEIGHT = 30;

    public PlayerNode(int startX, int startY) {
        x = startX;
        y = startY;
        speed = 10;
    }

    public void moveLeft() {
        if (x > 20) {
            x -= speed;
        }
    }

    public void moveRight(int screenWidth) {
        if (x + WIDTH < screenWidth - 20) {
            x += speed;
        }
    }

	public void draw(Graphics g) {
        g.setColor(new Color(0, 255, 220));
        int[] xPoints = {x, x + WIDTH / 2, x + WIDTH};
        int[] yPoints = {y + HEIGHT, y, y, + HEIGHT};
        g.fillPolygon(xPoints, yPoints, 3);

        g.setColor(Color.WHITE);
        g.fillOval(x + WIDTH / 2 - 6, y + 10, 12, 12);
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
