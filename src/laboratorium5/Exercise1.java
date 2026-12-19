package laboratorium5;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Exercise1 extends JFrame {
    private static final int WIDTH = 600;
    private static final int HEIGHT = 400;
    private static final int GROUND_Y = 330;

    private final Object boardLock = new Object();
    private volatile boolean running = true;

    private int playerX = 40;
    private int playerY = GROUND_Y - 30;
    private final int playerSize = 30;
    private double velocityY = 0;
    private boolean onGround = true;

    private volatile boolean leftPressed = false;
    private volatile boolean rightPressed = false;
    private volatile boolean jumpPressed = false;

    private final List<Rectangle> platforms = List.of(
            new Rectangle(120, 250, 130, 15),
            new Rectangle(340, 190, 130, 15)
    );

    private final List<Rectangle> items = new ArrayList<>();
    private final List<Obstacle> obstacles = new ArrayList<>();
    private int score = 0;

    private JLabel scoreLabel;
    private JPanel gamePanel;

    public Exercise1() {
        setTitle("Zadanie 1 - Gra platformowa");
        setSize(WIDTH, HEIGHT + 50);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        obstacles.add(new Obstacle(220, GROUND_Y - 25, 25, 25, 3));
        obstacles.add(new Obstacle(360, 190 - 20, 20, 20, 2));

        scoreLabel = new JLabel("Wynik: 0   |   Sterowanie: Strzałki / A, D, Spacja");
        scoreLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                synchronized (boardLock) {
                    g.setColor(Color.DARK_GRAY);
                    g.fillRect(0, GROUND_Y, getWidth(), getHeight() - GROUND_Y);

                    g.setColor(Color.GRAY);
                    for (Rectangle p : platforms) {
                        g.fillRect(p.x, p.y, p.width, p.height);
                    }

                    g.setColor(Color.ORANGE);
                    for (Rectangle item : items) {
                        g.fillOval(item.x, item.y, item.width, item.height);
                    }

                    g.setColor(Color.RED);
                    for (Obstacle obs : obstacles) {
                        g.fillRect(obs.rect.x, obs.rect.y, obs.rect.width, obs.rect.height);
                    }

                    g.setColor(Color.BLUE);
                    g.fillRect(playerX, playerY, playerSize, playerSize);
                }
            }
        };
        gamePanel.setBackground(Color.WHITE);
        gamePanel.setFocusable(true);

        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) leftPressed = true;
                if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) rightPressed = true;
                if (code == KeyEvent.VK_UP || code == KeyEvent.VK_SPACE) jumpPressed = true;
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) leftPressed = false;
                if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) rightPressed = false;
                if (code == KeyEvent.VK_UP || code == KeyEvent.VK_SPACE) jumpPressed = false;
            }
        });

        add(scoreLabel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                running = false;
            }
        });

        startThreads();
        SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
    }

    private void startThreads() {
        new Thread(() -> {
            while (running) {
                synchronized (boardLock) {
                    updatePlayer();
                    checkCollisions();
                }
                gamePanel.repaint();
                sleepQuietly(20);
            }
        }, "PlayerThread").start();

        new Thread(() -> {
            while (running) {
                synchronized (boardLock) {
                    for (Obstacle obs : obstacles) {
                        obs.move(WIDTH);
                    }
                }
                gamePanel.repaint();
                sleepQuietly(30);
            }
        }, "ObstacleThread").start();

        new Thread(() -> {
            Random rand = new Random();
            while (running) {
                synchronized (boardLock) {
                    if (items.size() < 4) {
                        int choice = rand.nextInt(3);
                        int x, y;
                        if (choice == 0) {
                            x = 50 + rand.nextInt(WIDTH - 100);
                            y = GROUND_Y - 20;
                        } else {
                            Rectangle p = platforms.get(choice - 1);
                            x = p.x + 10 + rand.nextInt(p.width - 30);
                            y = p.y - 20;
                        }
                        items.add(new Rectangle(x, y, 16, 16));
                    }
                }
                gamePanel.repaint();
                sleepQuietly(2000);
            }
        }, "ItemSupplierThread").start();
    }

    private void updatePlayer() {
        if (leftPressed) playerX = Math.max(0, playerX - 4);
        if (rightPressed) playerX = Math.min(WIDTH - playerSize - 15, playerX + 4);

        if (jumpPressed && onGround) {
            velocityY = -12;
            onGround = false;
        }

        velocityY += 0.6;
        int nextY = (int) (playerY + velocityY);
        onGround = false;

        if (nextY + playerSize >= GROUND_Y) {
            playerY = GROUND_Y - playerSize;
            velocityY = 0;
            onGround = true;
            return;
        }

        if (velocityY >= 0) {
            for (Rectangle p : platforms) {
                boolean withinX = playerX + playerSize > p.x && playerX < p.x + p.width;
                boolean crossedTop = playerY + playerSize <= p.y && nextY + playerSize >= p.y;
                if (withinX && crossedTop) {
                    playerY = p.y - playerSize;
                    velocityY = 0;
                    onGround = true;
                    return;
                }
            }
        }

        playerY = nextY;
    }

    private void checkCollisions() {
        Rectangle playerRect = new Rectangle(playerX, playerY, playerSize, playerSize);

        Iterator<Rectangle> it = items.iterator();
        while (it.hasNext()) {
            if (playerRect.intersects(it.next())) {
                it.remove();
                score++;
                updateScoreLabel();
            }
        }

        for (Obstacle obs : obstacles) {
            if (playerRect.intersects(obs.rect)) {
                playerX = 40;
                playerY = GROUND_Y - playerSize;
                velocityY = 0;
                score = Math.max(0, score - 1);
                updateScoreLabel();
                break;
            }
        }
    }

    private void updateScoreLabel() {
        int currentScore = score;
        SwingUtilities.invokeLater(() ->
                scoreLabel.setText("Wynik: " + currentScore + "   |   Sterowanie: Strzałki / A, D, Spacja")
        );
    }

    private void sleepQuietly(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }

    private static class Obstacle {
        Rectangle rect;
        int dx;

        Obstacle(int x, int y, int w, int h, int dx) {
            this.rect = new Rectangle(x, y, w, h);
            this.dx = dx;
        }

        void move(int maxWidth) {
            rect.x += dx;
            if (rect.x <= 0 || rect.x + rect.width >= maxWidth - 15) {
                dx = -dx;
            }
        }
    }
}
