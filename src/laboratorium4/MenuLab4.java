package laboratorium4;

import javax.swing.*;
import java.awt.*;

public class MenuLab4 extends JFrame {
    public MenuLab4() {
        configureJFrame();
        configureUI();
    }

    private void configureJFrame() {
        setTitle("Laboratorium 4");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void configureUI() {
        JPanel mainPanel = new JPanel(new GridLayout(2,3,10,10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton task1Button = new JButton("Zadanie 1");
        JButton task2Button = new JButton("Zadanie 2");
        JButton task3Button = new JButton("Zadanie 3");
        JButton task4Button = new JButton("Zadanie 4");
        JButton task5Button = new JButton("Zadanie 5");
        JButton task6Button = new JButton("Zadanie 6");

        task1Button.addActionListener(e -> new Exercise1().setVisible(true));
        task2Button.addActionListener(e -> new Exercise2().setVisible(true));
        task3Button.addActionListener(e -> new Exercise3().setVisible(true));
        task4Button.addActionListener(e -> new Exercise4().setVisible(true));
        task5Button.addActionListener(e -> new Exercise5().setVisible(true));
        task6Button.addActionListener(e -> new Exercise6().setVisible(true));

        menuPanel.add(task1Button);
        menuPanel.add(task2Button);
        menuPanel.add(task3Button);
        menuPanel.add(task4Button);
        menuPanel.add(task5Button);
        menuPanel.add(task6Button);

        mainPanel.add(menuPanel, BorderLayout.CENTER);

        add(mainPanel);
    }
}
