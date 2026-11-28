import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;


public class Virus {

    private int x, y, speed;
    private BufferedImage virusImage;
    private boolean alive;

    public Virus(int startX, int startY) {
        x = startX;
        y = startY;
        speed = 2;
        alive = true;

        try {
            virusImage = ImageIO.read(new File("virus.png")); // insert file name
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void move() {
        x += speed;
    }

    public void reverseDirection() {
        speed -= speed;
        y += 15;
    }

    public GlitchBomb dropBomb() {
        if (Math.random() < 0.005) {
            return new GlitchBomb(x + getWidth() / 2, y + getHeight());
        }
        return null;
    }

    @Override
	public void paintComponent(Graphics g) {
        if (alive) {
            g.drawImage(virusImage, x, y, null);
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
        return virusImage.getWidth() - 10;
    }

    public int getHeight() {
        return virusImage.getHeight() - 10;
    }
}