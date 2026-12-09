package laboratorium4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Exercise3 extends JFrame {
    private JTextField textField;
    private JLabel statusLabel;

    public Exercise3() {
        configureJFrame();
        configureUI();
    }

    private void configureJFrame() {
        setTitle("Zadanie 3");
        setSize(450, 180);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void configureUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10,10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        mainPanel.setFocusable(true);

        textField = new JTextField();
        statusLabel = new JLabel("Tryb: pisanie");

        mainPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mainPanel.requestFocusInWindow();
                statusLabel.setText("Tryb: skróty klawiszowe");
            }
        });

        textField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                statusLabel.setText("Tryb: pisanie");
            }
        });

        mainPanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                char key = Character.toUpperCase(e.getKeyChar());

                if (key == 'A') {
                    textField.setForeground(Color.RED);
                } else if (key == 'B') {
                    textField.setForeground(Color.BLUE);
                } else if (key == 'C') {
                    textField.setText("");
                }
            }
        });

        mainPanel.add(textField, BorderLayout.CENTER);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);

        add(mainPanel);
    }
}
