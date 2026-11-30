import javax.swing.JPanel;
import javax.swing.JButton;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;


public class Screen extends JPanel implements KeyListener {

    private ArcadeGame game;
    private boolean inOptions;

    private JButton optionsButton;
    private JButton musicToggleButton;
    private JButton sfxToggleButton;
    private JButton backButton;


    public Screen() {
        inOptions = false;
       
        setPreferredSize(new Dimension(1512, 982));
        setBackground(Color.BLACK);
        setLayout(null);

        game = new ArcadeGame();

        setFocusable(true);
        addKeyListener(this);

        initMenuButtons();
    }

    private void initMenuButtons() {
        // options button
        optionsButton = new JButton("OPTIONS / AUDIO SETTINGS");
        optionsButton.setBounds(606, 725, 300, 45);
        optionsButton.setFocusable(false);
        optionsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                inOptions = true;
                updateButtonVisibility();
                repaint();
            }
        });
        add(optionsButton);

        musicToggleButton = new JButton("MUSIC: ON");
        musicToggleButton.setBounds(520, 380, 400, 50);
        musicToggleButton.setFocusable(false);
        musicToggleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                game.toggleMusic();
                if (game.isMusicEnabled()) {
                    musicToggleButton.setText("MUSIC: ON");
                } else {
                    musicToggleButton.setText("MUSIC: OFF");
                }

            }
        });
        add(musicToggleButton);


        sfxToggleButton = new JButton("SOUND EFFECTS: ON");
        sfxToggleButton.setBounds(520, 450, 400, 50);
        sfxToggleButton.setFocusable(false);
        sfxToggleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                game.toggleSfx();
                if (game.isSfxEnabled()) {
                    sfxToggleButton.setText("SOUND EFFECTS: ON");
                } else {
                    sfxToggleButton.setText("SOUND EFFECTS: OFF");
                }

            }
        });
        add(sfxToggleButton);

        // options button
        backButton = new JButton("BACK TO MAIN MENU");
        backButton.setBounds(570, 540, 300, 45);
        backButton.setFocusable(false);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                inOptions = false;
                updateButtonVisibility();
                repaint();
            }
        });
        add(backButton);

        updateButtonVisibility();

    }

    private void updateButtonVisibility() {
        boolean isStartScreen = (game.getState() == 0);

        if (isStartScreen && !inOptions) {
            optionsButton.setVisible(true);
            musicToggleButton.setVisible(false);
            sfxToggleButton.setVisible(false);
            backButton.setVisible(false);
        } else if (isStartScreen && inOptions) {
            optionsButton.setVisible(false);
            musicToggleButton.setVisible(true);
            sfxToggleButton.setVisible(true);
            backButton.setVisible(true);
        } else {
            optionsButton.setVisible(false);
            musicToggleButton.setVisible(false);
            sfxToggleButton.setVisible(false);
            backButton.setVisible(false);
        }
    
    }

    public void animate() {
        while(true) {
            try {
                Thread.sleep(10);
            } catch(InterruptedException ex) {
                Thread.currentThread().interrupt();
            }

            game.update();
            game.checkCollisions();
            updateButtonVisibility();
            repaint();

        }
        
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (game.getState() == 0) {
            if (!inOptions) {
                game.draw(g);
            } else {
                game.draw(g);
                g.setColor(new Color(10, 15, 30, 240));
                g.fillRoundRect(420, 200, 600, 440, 30, 30);
                g.setColor(new Color(0, 255, 220));
                g.drawRoundRect(420, 200, 600, 440, 30, 30);

                g.setFont(new Font("Monospaced", Font.BOLD, 32));
                g.setColor(new Color(0, 255, 220));
                g.drawString("AUDIO PREFERENCES", 545, 260);
            }
        } else {
            game.draw(g);
        }
    }



    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        System.out.println(key);

        if (game.getState() == 1 || game.getState() == 2) {
            if (key == 37 || key == 65) {
                game.movePlayerLeft();
            }
            if (key == 39 || key == 68) {
                game.movePlayerRight();
            }
        }
        
        if (key == 32) {
            game.firePacket();
            updateButtonVisibility();
                
        }
        if (key == 57) {
            game.triggerTestKey();
            updateButtonVisibility();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

}
