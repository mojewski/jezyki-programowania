package laboratorium4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;

public class Exercise2 extends JFrame {
    private Rectangle2D.Double square;
    private Ellipse2D.Double circle;

    private RectangularShape selectedShape = null;
    private double offsetX;
    private double offsetY;

    public Exercise2() {
        configureJFrame();
        configureUI();
    }

    private void configureJFrame() {
        setTitle("Zadanie 2");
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

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if(square.contains(e.getPoint())) {
                    selectedShape = square;
                } else if (circle.contains(e.getPoint())) {
                    selectedShape = circle;
                } else {
                    selectedShape = null;
                }

                if(selectedShape != null) {
                    offsetX = e.getX() - selectedShape.getX();
                    offsetY = e.getY() - selectedShape.getY();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                selectedShape = null;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if(selectedShape != null) {
                    double newX = e.getX() - offsetX;
                    double newY = e.getY() - offsetY;
                    selectedShape.setFrame(newX, newY, selectedShape.getWidth(), selectedShape.getHeight());
                    canva.repaint();
                }
            }
        };

        canva.addMouseListener(mouseAdapter);
        canva.addMouseMotionListener(mouseAdapter);

        add(canva);
    }
}
