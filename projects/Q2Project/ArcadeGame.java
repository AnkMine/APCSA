import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;
import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;


public class ArcadeGame {

    private final int SCREEN_WIDTH = 1512;
    private final int SCREEN_HEIGHT = 982;

    private int state;

    private PlayerNode player;
    private Virus[] virusArray;
    private FirewallBlock[] firewallArray;
    private DataPacket[] packetArray;
    private GlitchBomb[] bombArray;

    private int score;
    private int lives;
    private int malwareDestroyed;
    private int totalShotsFired;
    private int totalHits;
    private boolean victory;

    private boolean musicEnabled;
    private boolean sfxEnabled;
    private Clip bgMusic;
    private Clip sfxClip;

    public ArcadeGame() {
        this.state = 0;
        this.musicEnabled = true;
        this.sfxEnabled = true;
        initAudio();
        resetGameStats();
        setupLevel(1);
    }

    public void resetGameStats() {
        this.score = 0;
        this.lives = 3;
        this.malwareDestroyed = 0;
        this.totalShotsFired = 0;
        this.totalHits = 0;
        this.victory = false;
    }
    
    public void setupLevel(int level) {
        player = new PlayerNode(SCREEN_WIDTH / 2 - 35, SCREEN_HEIGHT - 100);

        packetArray = new DataPacket[30];
        bombArray = new GlitchBomb[40];

        firewallArray = new FirewallBlock[4];
        int spacing = SCREEN_WIDTH / 5;
        for (int i = 0; i < firewallArray.length; i++) {
            firewallArray[i] = new FirewallBlock(spacing * (i + 1) - 40, SCREEN_HEIGHT - 230);
        }

        int rows;
        int cols;

        if (level == 1) {
            rows = 3;
            cols = 7;
        } else {
            rows = 4;
            cols = 9;
        }

        virusArray = new Virus[rows * cols];

        int index = 0;
        int startX = 220;
        int startY = 90;
        int xGap = 110;
        int yGap = 80;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                virusArray[index] = new Virus(startX + (c * xGap), startY + (r * yGap));
                index++;
            }
        }
    }

    private void initAudio() {
        try {
            File musicFile = new File("");
            if (musicFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(musicFile);
                bgMusic = AudioSystem.getClip();
                bgMusic.open(audioStream);
            }
        } catch (Exception e) {
            // audio file is extra feature, if error let it be
        }
    }

    public void toggleMusic() {
        musicEnabled = !musicEnabled;
        if (bgMusic != null) {
            if (musicEnabled && (state == 1 || state == 1)) {
                bgMusic.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                bgMusic.stop();
            }
        }
    }

    public void toggleSfx() {
        sfxEnabled = !sfxEnabled;
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public boolean isSfxEnabled() {
        return sfxEnabled;
    }

    private void playSoundEffect(String filename) {
        if (!sfxEnabled) {
            return;
        }
        try {
            File sfxFile = new File(filename);
            if (sfxFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(sfxFile);
                Clip clip = AudioSystem.getClip();
                bgMusic.open(audioStream);
                clip.start();
            }
        } catch (Exception e) {
            // audio file is extra feature, if error let it be
        }
    }

    // main game loop called every animation frame
    public void update() {
        if (state != 1 && state !=2) {
            return;
        }

        // update virus grid movement and wall bouncing
        boolean hitWall = false;
        int activeViruses = 0;
        
        for(int i = 0; i < virusArray.length; i++) {
            Virus v = virusArray[i];
            if (v != null && v.isAlive()) {
                activeViruses++;
                v.move();

                if (state == 2) {
                    v.move();
                }

                if (v.getX() <= 30 || v.getX() + v.getWidth() >= SCREEN_WIDTH - 30) {
                    hitWall = true;
                }

                if (v.getY() + v.getHeight() >= SCREEN_HEIGHT - 130) {
                    lives = 0;
                    state = 3;
                    return;
                }

                GlitchBomb newBomb = v.dropBomb();
                if (newBomb != null) {
                    for (int bIdx = 0; bIdx < bombArray.length; bIdx++) {
                        if (bombArray[bIdx] == null || !bombArray[bIdx].isActive()) {
                            bombArray[bIdx] = newBomb;
                            break;
                        }
                    }
                }
            }
        }
        
        if (hitWall) {
            for (int i = 0; i < virusArray.length; i++) {
                if(virusArray[i] != null & virusArray[i].isAlive()) {
                    virusArray[i].reverseDirection();
                }
            }
        }

        if (activeViruses == 0) {
            if (state == 1) {
                state = 2;
                setupLevel(2);
            } else if (state == 2) {
                victory = true;
                state = 3;
                if (bgMusic != null) {
                    bgMusic.stop();
                }
            }

            return;
        }

        // update player dataPacket projectiles
        for (int i = 0; i < packetArray.length; i++) {
            if (packetArray[i] != null && packetArray[i].isActive()) {
                packetArray[i].move();
            }
        }

        // update enemy glitch bomb projectiles
        for (int i = 0; i < bombArray.length; i++) {
            if (bombArray[i] != null && bombArray[i].isActive()) {
                bombArray[i].move(SCREEN_HEIGHT);
            }
        }

    }

    private boolean isOverlapping(int x1, int y1 , int w1, int h1, int x2, int y2, int w2, int h2) {
        return x1 < x2 + w2 &&
               x1 + w1 > x2 &&
               y1 < y2 + h2 &&
               y1 + h1 > y2;
    }

    public void checkCollisions() {
        if (state != 1 && state != 2) {
            return;
        }

        // player dataPackets vs virus and firewall barriers
        for (int i = 0; i < packetArray.length; i++) {
            DataPacket p = packetArray[i];
            if (p == null || !p.isActive()) {
                continue;
            }

            // check collision wiht viruses
            for (int j = 0; j < virusArray.length; j++) {
                Virus v = virusArray[j];
                if (v != null && v.isAlive()) {
                    if (isOverlapping(p.getX(), p.getY(), p.getWidth(), p.getHeight(),
                                      v.getX(), v.getY(), v.getWidth(), v.getHeight())) {
                        
                        p.setActive(false);
                        v.setAlive(false);
                        if (state == 1) {
                            score += 100;
                        } else {
                            score += 200;
                        }
                        malwareDestroyed++;
                        totalHits++;
                        playSoundEffect("hit.wav");
                        break;
                    }
                }
            }

            // check if player shot hits their own firewall cover
            if (p.isActive()) {
                for (int k = 0; k < firewallArray.length; k++) {
                    FirewallBlock fb = firewallArray[k];
                    if (fb != null && fb.getHealth() > 0) {
                        if (isOverlapping(p.getX(), p.getY(), p.getWidth(), p.getHeight(),
                                          fb.getX(), fb.getY(), fb.getWidth(), fb.getHeight())) {

                            p.setActive(false);
                            break;   
                        }           
                    }
                }
            }
        }

        // enemy glitchBombs vs firewall barries and playerNode
        for (int i = 0; i < bombArray.length; i++) {
            GlitchBomb b = bombArray[i];
            if (b == null || !b.isActive()) {
                continue;
            }

            // check collision with firewall barriers
            for (int k = 0; k < firewallArray.length; k++) {
                FirewallBlock fb = firewallArray[k];
                if (fb != null && fb.getHealth() > 0) {
                    if (isOverlapping(b.getX(), b.getY(), b.getWidth(), b.getHeight(),
                                      fb.getX(), fb.getY(), fb.getWidth(), fb.getHeight())) {

                        b.setActive(false);
                        fb.takeDamage();
                        playSoundEffect("shield_hit.wav");
                        break;   
                    }    
                }
            }


            // check collision wiht playerNode
            if (b.isActive() && isOverlapping(b.getX(), b.getY(), b.getWidth(), b.getHeight(),
                                              player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
                
                b.setActive(false);
                lives--;
                playSoundEffect("damage.wav");

                if(lives <= 0) {
                    victory = false;
                    state = 3;
                    if (bgMusic != null) {
                        bgMusic.stop();
                    }
                }

            }
        }


    }
    
    // spawns an upward dataPacket from the player's position
    public void firePacket() {

        if (state == 0 || state == 3) {
            resetGameStats();
            state = 1;
            setupLevel(1);
            if(musicEnabled && bgMusic != null) {
                bgMusic.loop(Clip.LOOP_CONTINUOUSLY);

            }
            return;
        }

        for (int i = 0; i < packetArray.length; i++) {
            if (packetArray[i] == null || !packetArray[i].isActive()) {
                int spawnX = player.getX() + (player.getWidth() / 2) - 5;
                int spawnY = player.getY() - 15;
                packetArray[i] = new DataPacket(spawnX, spawnY);
                totalShotsFired++;
                playSoundEffect("laser.wav");
                break;
            }
        }
    }

    private void spawnGlitchBomb(int x, int y) {
        for (int i = 0; i < bombArray.length; i++) {
            if (bombArray[i] == null || !bombArray[i].isActive()){
                bombArray[i] = new GlitchBomb(x, y);
                break;
            }
        }
    }

    // player movement methods from screen.keyPressed()
    public void movePlayerLeft() {
        if ((state == 1 || state == 2) && player != null) {
            player.moveLeft();
            player.moveLeft();
        }
    }

    public void movePlayerRight() {
        if ((state == 1 || state == 2) && player != null) {
            player.moveRight(SCREEN_WIDTH);
            player.moveRight(SCREEN_WIDTH);
        }
    }

    // testing key logic '9'
    public void triggerTestKey() {
        if (state == 0) {
            state = 1;
            setupLevel(1);
        } else if (state == 1) {
            state = 2;
            setupLevel(2);
        } else if (state == 2) {
            victory = true;
            state = 3;
            if (bgMusic != null) {
                bgMusic.stop();
            }
        } else if (state == 3) {
            state = 0;
        }
    }

    public int getState() {
        return state;
    }

    public PlayerNode getPlayer() {
        return player;
    }


    // GRAPHICS RENDERING METHODS

    public void draw(Graphics g) {
        if (state == 0) { 
            drawStartScreen(g);
        } else if (state == 1) {
            drawLevel1Background(g);
            drawGameplayEntities(g);
            drawHUD(g, "LEVEL 1: CLEAN SYSTEM CIRCUIT");
        } else if (state == 2) {
            drawLevel2Background(g);
            drawGameplayEntities(g);
            drawHUD(g, "LEVEL 2: CORRUPTED NEON CORE");
        } else if (state == 3) {
            drawEndScreen(g);
        }
    }

    private void drawStartScreen(Graphics g) {
        drawLevel1Background(g);

        // outer frame
        g.setColor(new Color(0, 180, 160));
        g.drawRect(196, 110, 1120, 740);
        g.setColor(new Color(2, 6, 14, 250));
        g.fillRect(197, 111, 1118, 738);

        // corner brackets
        g.setColor(new Color(0, 255, 200));
        int bLen = 24;
        // Top-Left
        g.drawLine(190, 110, 190 + bLen, 110);
        g.drawLine(196, 104, 196, 104 + bLen);
        // Top-Right
        g.drawLine(1322, 110, 1322 - bLen, 110);
        g.drawLine(1316, 104, 1316, 104 + bLen);
        // Bottom-Left
        g.drawLine(190, 850, 190 + bLen, 850);
        g.drawLine(196, 856, 196, 856 - bLen);
        // Bottom-Right
        g.drawLine(1322, 850, 1322 - bLen, 850);
        g.drawLine(1316, 856, 1316, 856 - bLen);

        // title
        g.setFont(new Font("Monospaced", Font.BOLD, 46));
        g.setColor(new Color(0, 255, 200));
        g.drawString("==[ CYBER FIREWALL DEFENDER ]==", 350, 180);

        // short briefing
        g.setColor(new Color(0, 90, 100));
        g.drawRect(240, 220, 1032, 120);
        g.setFont(new Font("Monospaced", Font.PLAIN, 20));
        g.setColor(Color.WHITE);
        g.drawString("> SYSTEM MISSION: Eliminate descending malware grid formations.", 275, 270);
        g.drawString("> TACTICS: Utilize destructible firewall cover & intercept glitch-bombs.", 275, 310);

        // commands box
        g.setColor(new Color(0, 130, 120));
        g.drawRect(240, 365, 1032, 270);
        
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(new Color(255, 220, 50));
        g.drawString("COMMANDS:", 275, 410);

        g.setFont(new Font("Monospaced", Font.PLAIN, 19));
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("[ A / D ] or [ LEFT / RIGHT ]  ->  Move Player (System Core)", 275, 465);
        g.drawString("[ SPACEBAR ]                   ->  Fire Data-Packet & Start", 275, 515);
        g.drawString("[ 9 ]                          ->  Testing Key (Skip Level)", 275, 565);
        g.drawString("[ OPTIONS BUTTON BELOW ]       ->  Configure Audio Systems", 275, 615);


        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        g.setColor(new Color(50, 255, 120));
        g.drawString(">>> PRESS [SPACEBAR] TO BEGIN <<<", 540, 685);

    }

    // drawing level 1 background
    private void drawLevel1Background(Graphics g) {
        g.setColor(new Color(4, 10, 18));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        g.setColor(new Color(12, 35, 55));
        
        for (int x = 0; x < SCREEN_WIDTH; x += 126) {
            g.drawLine(x, 0, x, SCREEN_HEIGHT);
        }
        
        for (int y = 0; y < SCREEN_HEIGHT; y += 122) {
            g.drawLine(0, y, SCREEN_WIDTH, y);
        }

        g.setColor(new Color(0, 160, 180, 110));
        for (int x = 126; x < SCREEN_WIDTH; x += 378) {
            for (int y = 122; y < SCREEN_HEIGHT; y += 366) {
                // Outer node housing
                g.drawRect(x - 14, y - 14, 28, 28);
                // Central processor core
                g.fillRect(x - 5, y - 5, 10, 10);
                // Orthogonal data-bus lines
                g.drawLine(x + 14, y, x + 110, y);
                g.drawLine(x, y + 14, x, y + 90);
                // Diagonal trace accents
                g.drawLine(x + 14, y + 14, x + 50, y + 50);
            }
        }
    }

    // drawing level 2 background
    private void drawLevel2Background(Graphics g) {
        g.setColor(new Color(22, 8, 28));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        g.setColor(new Color(90, 20, 75));
        for (int x = 0; x < SCREEN_WIDTH; x += 90) {
            g.drawLine(x, 0, x, SCREEN_HEIGHT);
        }

        for (int y = 0; y < SCREEN_HEIGHT; y += 90) {
            g.drawLine(0, y, SCREEN_WIDTH, y);
        }

        g.setColor(new Color(220, 30, 100, 85));
        for (int x = 90; x < SCREEN_WIDTH; x += 270) {
            for (int y = 90; y < SCREEN_HEIGHT; y += 270) {
                g.drawOval(x - 25, y - 25, 50, 50);
                g.drawLine(x - 35, y, x + 35, y);
                g.drawLine(x, y - 35, x, y + 35);
            }
        }
    }

    private void drawGameplayEntities(Graphics g) {
        for (int i = 0; i < firewallArray.length; i++) {
            if (firewallArray[i] != null && firewallArray[i].getHealth() > 0) {
                firewallArray[i].draw(g);
            }
        }

        if (player != null) {
            player.draw(g);
        }

        for (int i = 0; i < virusArray.length; i++) {
            if (virusArray[i] != null && virusArray[i].isAlive()) {
                virusArray[i].draw(g);
            }
        }

        for (int i = 0; i < packetArray.length; i++) {
            if (packetArray[i] != null && packetArray[i].isActive()) {
                packetArray[i].draw(g);
            }
        }

        for (int i = 0; i < bombArray.length; i++) {
            if (bombArray[i] != null && bombArray[i].isActive()) {
                bombArray[i].draw(g);
            }
        }
    }

    private void drawHUD(Graphics g, String levelTitle) {
        g.setColor(new Color(10, 15, 25, 200));
        g.fillRect(0, 0, SCREEN_WIDTH, 50);
        g.setColor(new Color(0, 255, 220));
        g.drawLine(0, 50, SCREEN_WIDTH, 50);

        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(Color.WHITE);
        g.drawString("SCORE: " + score, 40, 33);

        g.setColor(new Color(0, 255, 220));
        g.drawString(levelTitle, 580, 33);

        if (lives > 1) {
            g.setColor(new Color(50, 255, 100)); // Green
        } else {
            g.setColor(new Color(255, 70, 70));  // Red
        }

        g.drawString("SYSTEM INTEGRITY (LIVES): " + lives, 1120, 33);

    }

    private void drawEndScreen(Graphics g) {
        drawLevel2Background(g);


        if (victory) {
            g.setColor(new Color(0, 220, 100));
        } else {
            g.setColor(new Color(220, 50, 50));
        }

        g.drawRect(256, 180, 1000, 620);
        g.setColor(new Color(15, 5, 12, 245));
        g.fillRect(257, 181, 998, 618);

        // Game end status header
        g.setFont(new Font("Monospaced", Font.BOLD, 44));
        if (victory) {
            g.setColor(new Color(0, 255, 120));
            g.drawString(">> SYSTEM DEFENSE SUCCESSFUL <<", 390, 260);
        } else {
            g.setColor(new Color(255, 60, 60));
            g.drawString(">> SYSTEM BREACH AND LOSS <<", 420, 260);
        }

        // Stats divider line
        g.drawLine(330, 290, 1180, 290);

        // Accuracy calculation
        double accuracy = (totalShotsFired > 0) ? ((double) totalHits / totalShotsFired) * 100.0 : 0.0;
        String formattedAccuracy = (Math.round(accuracy * 10.0) / 10.0) + "%";

        // Statistics readouts centered inside the 1000px frame
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(Color.WHITE);
        g.drawString("FINAL SCORE:              " + score, 400, 370);
        g.drawString("MALWARE DESTROYED:        " + malwareDestroyed, 400, 430);
        g.drawString("DATA-PACKETS FIRED:       " + totalShotsFired, 400, 490);
        g.drawString("FIRING ACCURACY:          " + formattedAccuracy, 400, 550);

        // Action Prompt
        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        g.setColor(new Color(0, 255, 200));
        g.drawString("PRESS [SPACEBAR] TO REBOOT  |  PRESS [9] FOR MAIN MENU", 360, 670);
    }

}