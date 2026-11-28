import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;


public class GlitchBomb {

    private int x, y, speed;
    private BufferedImage bombImage;
    private boolean active;

    public GlitchBomb(int startX, int startY) {
        x = startX;
        y = startY;
        speed = 4;
        active = true;



        try {
            bombImage = ImageIO.read(new File("objects/glitchbomb.png")); // insert file name
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void move(int screenHeight) {
        y += speed;
        if (y > screenHeight) { 
            active = false;
        }
    }


	public void paintComponent(Graphics g) {
        if (active) {
            g.drawImage(bombImage, x, y, null);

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
        return bombImage.getWidth() - 10;
    }

    public int getHeight() {
        return bombImage.getHeight() - 10;
    }
}