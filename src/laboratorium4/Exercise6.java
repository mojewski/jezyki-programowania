package laboratorium4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;

public class Exercise6 extends JFrame {
    private Rectangle2D.Double square;
    private Ellipse2D.Double circle;
    private RectangularShape selectedShape;

    private boolean shiftActive = false;
    private boolean ctrlActive = false;

    private JLabel infoLabel;

    public Exercise6() {
        configureJFrame();
        configureUI();
    }

    private void configureJFrame() {
        setTitle("Zadanie 6");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void configureUI() {
        square = new Rectangle2D.Double(60, 80, 100, 100);
        circle = new Ellipse2D.Double(240, 80, 100, 100);
        selectedShape = square;

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel canva = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D graphics2D = (Graphics2D) g;

                drawShape(graphics2D, square, Color.RED);
                drawShape(graphics2D, circle, Color.BLUE);
            }
        };
        canva.setBackground(Color.WHITE);
        canva.setFocusable(true);

        JPanel sidePanel = new JPanel(new GridLayout(3, 1, 5, 10));
        sidePanel.setPreferredSize(new Dimension(210, 0));
        sidePanel.setBorder(BorderFactory.createTitledBorder("Klawiatura"));

        infoLabel = new JLabel("Wybrana: kwadrat");
        JLabel shiftLabel = new JLabel("Shift: zmiana koloru");
        JLabel ctrlLabel = new JLabel("Ctrl: zmiana kształtu");

        sidePanel.add(infoLabel);
        sidePanel.add(shiftLabel);
        sidePanel.add(ctrlLabel);

        canva.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                canva.requestFocusInWindow();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (circle.contains(e.getPoint())) {
                    selectedShape = circle;
                    infoLabel.setText("Wybrana: koło");
                } else if (square.contains(e.getPoint())) {
                    selectedShape = square;
                    infoLabel.setText("Wybrana: kwadrat");
                }
            }
        });

        canva.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
                    shiftActive = true;
                    canva.repaint();
                } else if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    ctrlActive = true;
                    canva.repaint();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
                    shiftActive = false;
                    canva.repaint();
                } else if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    ctrlActive = false;
                    canva.repaint();
                }
            }
        });

        mainPanel.add(canva, BorderLayout.CENTER);
        mainPanel.add(sidePanel, BorderLayout.EAST);

        add(mainPanel);
        SwingUtilities.invokeLater(canva::requestFocusInWindow);
    }

    private void drawShape(Graphics2D g2d, RectangularShape original, Color baseColor) {
        boolean isSelected = (original == selectedShape);

        if (isSelected && shiftActive) {
            g2d.setColor(Color.GREEN);
        } else {
            g2d.setColor(baseColor);
        }

        if (isSelected && ctrlActive) {
            double x = original.getX();
            double y = original.getY();
            double w = original.getWidth();
            double h = original.getHeight();

            if (original == square) {
                g2d.fill(new Ellipse2D.Double(x, y, w, h));
            } else {
                g2d.fill(new Rectangle2D.Double(x, y, w, h));
            }
        } else {
            g2d.fill(original);
        }
    }
}