package laboratorium4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RectangularShape;

public class Exercise5 extends JFrame {
    private Rectangle2D.Double square;
    private Ellipse2D.Double circle;
    private RectangularShape selectedShape;

    private JLabel cursorLabel;
    private JLabel buttonLabel;
    private JLabel shapeLabel;

    public Exercise5() {
        configureJFrame();
        configureUI();
    }

    private void configureJFrame() {
        setTitle("Zadanie 5");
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

                graphics2D.setColor(Color.RED);
                graphics2D.fill(square);

                graphics2D.setColor(Color.BLUE);
                graphics2D.fill(circle);
            }
        };
        canva.setBackground(Color.WHITE);

        JPanel sidePanel = new JPanel(new GridLayout(4, 1, 5, 10));
        sidePanel.setPreferredSize(new Dimension(210, 0));
        sidePanel.setBorder(BorderFactory.createTitledBorder("Zdarzenia myszy"));

        cursorLabel = new JLabel("Kursor: poza obszarem");
        buttonLabel = new JLabel("Przycisk: brak");
        shapeLabel = new JLabel("Wybrana figura: kwadrat");
        JLabel wheelLabel = new JLabel("Scroll: zmiana rozmiaru");

        sidePanel.add(cursorLabel);
        sidePanel.add(buttonLabel);
        sidePanel.add(shapeLabel);
        sidePanel.add(wheelLabel);

        canva.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                cursorLabel.setText("Kursor: wewnątrz obszaru");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                cursorLabel.setText("Kursor: poza obszarem");
            }

            @Override
            public void mousePressed(MouseEvent e) {
                buttonLabel.setText("Przycisk: naciśnięty");

                if (circle.contains(e.getPoint())) {
                    selectedShape = circle;
                    shapeLabel.setText("Wybrana figura: koło");
                } else if (square.contains(e.getPoint())) {
                    selectedShape = square;
                    shapeLabel.setText("Wybrana figura: kwadrat");
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                buttonLabel.setText("Przycisk: zwolniony");
            }
        });

        canva.addMouseWheelListener((MouseWheelEvent e) -> {
            if (selectedShape != null) {
                double delta = -e.getWheelRotation() * 10;
                double newWidth = selectedShape.getWidth() + delta;
                double newHeight = selectedShape.getHeight() + delta;

                if (newWidth >= 20 && newWidth <= 300) {
                    double newX = selectedShape.getX() - delta / 2.0;
                    double newY = selectedShape.getY() - delta / 2.0;
                    selectedShape.setFrame(newX, newY, newWidth, newHeight);
                    canva.repaint();
                }
            }
        });

        mainPanel.add(canva, BorderLayout.CENTER);
        mainPanel.add(sidePanel, BorderLayout.EAST);

        add(mainPanel);
    }
}