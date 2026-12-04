import javax.swing.JFrame;

// this class creates the frame and shows the game window
public class Runner {

    // main method
    public static void main(String[] args) {


        JFrame frame = new JFrame("Cyber Defender");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Screen screen = new Screen();
        frame.add(screen);

        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // run the game loop off the event thread so key presses and buttons still work
        // (same animate() pattern as classwork, just started on its own thread)
        Thread gameLoop = new Thread() {
            public void run() {
                screen.animate();
            }
        };
        gameLoop.start();


        
    }
}
