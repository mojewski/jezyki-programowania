package laboratorium4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Exercise1 extends JFrame {
    private JTextField textField;

    public Exercise1() {
        configureJFrame();
        configureUI();
    }

    private void configureJFrame() {
        setTitle("Zadanie 1");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void configureUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        textField = new JTextField();
        textField.setToolTipText("Kliknij tutaj, aby wypisać współrzędne");

        textField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("\nKliknięto w współrzędne X: " + e.getX() + " Y: " + e.getY());
            }
        });

        mainPanel.add(new JLabel("Kliknij w pole tekstowe poniżej!"), BorderLayout.NORTH);
        mainPanel.add(textField, BorderLayout.CENTER);

        add(mainPanel);
    }
}
