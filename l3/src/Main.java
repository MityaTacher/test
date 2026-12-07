import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    public Main() {
        setSize(700, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        RunningString string = new RunningString();
        add(string);
    }

    static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}

class RunningString extends JPanel implements Runnable {

    private final String test = "12345678901234567890-0=-0a`b";
    private int xCoord = 700;
    private int yCoord = 70;
    private volatile boolean isRunning = true;

    public RunningString() {
        setBackground(Color.BLACK);

        Thread animationThread = new Thread(this);
        animationThread.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);


        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2d.setFont(new Font("Courier New", Font.BOLD, 18));
        g2d.setColor(Color.RED);

        g2d.drawString(test, xCoord, yCoord);
    }

    @Override
    public void run() {
        while (isRunning) {
            xCoord -= 1;

            Font font = new Font("Courier New", Font.BOLD, 18);
            FontMetrics metrics = getFontMetrics(font);
            int textWidth = metrics.stringWidth(test);

            if (xCoord < -textWidth) {
                xCoord = getWidth();
                yCoord = getHeight()/2;
                System.out.println(getHeight());
            }

            repaint();

            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                isRunning = false;
            }
        }
    }

    public void stopAnim() {
        isRunning = false;
    }
}
