package laboratorium4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;

public class Exercise4 extends JFrame {
    private Rectangle2D.Double square;
    private Ellipse2D.Double circle;

    private RectangularShape animatedShape = null;
    private Timer animationTimer;
    private double dx = 0;
    private double dy = 0;
    private int stepsRemaining = 0;

    public Exercise4() {
        configureJFrame();
        configureUI();
    }

    private void configureJFrame() {
        setTitle("Zadanie 4");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void configureUI() {
        square = new Rectangle2D.Double(60, 80, 100, 100);
        circle = new Ellipse2D.Double(240,80,100,100);

        JPanel canva = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D graphics2D = (Graphics2D) g;

                graphics2D.setColor(Color.RED);
                graphics2D.fill(square);

                graphics2D.setColor(Color.BLUE);
                graphics2D.fill(circle);
            }
        };

        canva.setBackground(Color.WHITE);

        animationTimer = new Timer(15, e -> {
            if (animatedShape != null && stepsRemaining > 0) {
                double nextX = animatedShape.getX() + dx;
                double nextY = animatedShape.getY() + dy;

                double maxX = canva.getWidth() - animatedShape.getWidth();
                double maxY = canva.getHeight() - animatedShape.getHeight();

                if (nextX <= maxX && nextY <= maxY) {
                    animatedShape.setFrame(nextX, nextY, animatedShape.getWidth(), animatedShape.getHeight());
                    stepsRemaining--;
                    canva.repaint();
                } else {
                    animationTimer.stop();
                }
            } else {
                animationTimer.stop();
            }
        });

        canva.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                RectangularShape clicked = null;
                if (circle.contains(e.getPoint())) {
                    clicked = circle;
                } else if (square.contains(e.getPoint())) {
                    clicked = square;
                }

                if (clicked != null) {
                    animatedShape = clicked;

                    double offsetFromCenterX = e.getX() - clicked.getCenterX();
                    double offsetFromCenterY = e.getY() - clicked.getCenterY();

                    if (offsetFromCenterX >= offsetFromCenterY) {
                        dx = 3;
                        dy = 0;
                    } else {
                        dx = 0;
                        dy = 3;
                    }

                    stepsRemaining = 40;
                    animationTimer.restart();
                }
            }
        });

        add(canva);
    }
}
