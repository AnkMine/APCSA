import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;


import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;


public class Screen extends JPanel implements KeyListener {

    private ArcadeGame game;


    public Screen() {
        setPreferredSize(new Dimesnsion(1440, 900));
        setBackground(Color.BLACK);

        game = new ArcadeGame();

        setFocusable(true);
        addKeyListener(this);
    }

    public void animate() {
        game.update();
        game.checkCollisions();
        repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if(game.getState() == 0) {
            g.setColor(Color.WHITE);
            g.drawString("CYBER DEFENDER -- Press SPACE to Start", 400, 450);
        } else if (game.getState() == 1 || game.getState() == 2) {
            // gameplay rendering handled thorugh arcadeGame.java
        } else if (game.getState() = 3) {
            g.setColor(Color.WHITE);
            g.drawString("GAME OVER -- Final Statistic", 500, 450);
        }
    }



    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        System.out.println(key);

        if (key == 37 || key == 65) {
            // player left movement
        }
        if (key == 39 || key == 68) {
            // player right movement
        }
        if (key == 32) {
            game.firePacket();
        }
        if (key == 57) {
            game.triggerTestKey();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

}
