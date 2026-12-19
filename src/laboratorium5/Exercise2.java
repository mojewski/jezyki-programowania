package laboratorium5;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class Exercise2 extends JFrame {
    private volatile boolean running = true;
    private final Timer uiTimer;

    public Exercise2() {
        setTitle("Zadanie 2 - System monitorowania czujników");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        SensorBuffer tempBuffer = new SensorBuffer(20);
        SensorBuffer humBuffer = new SensorBuffer(20);
        SensorBuffer pressBuffer = new SensorBuffer(20);

        SensorPanel tempPanel = new SensorPanel("Temperatura", "°C", 15, 35, Color.RED, tempBuffer);
        SensorPanel humPanel = new SensorPanel("Wilgotność", "%", 20, 90, Color.BLUE, humBuffer);
        SensorPanel pressPanel = new SensorPanel("Ciśnienie", "hPa", 990, 1030, Color.GREEN.darker(), pressBuffer);

        setLayout(new GridLayout(3, 1, 10, 10));
        add(tempPanel);
        add(humPanel);
        add(pressPanel);

        new Thread(new SensorWorker(tempBuffer, 15, 35, 22, 500), "TemperatureThread").start();
        new Thread(new SensorWorker(humBuffer, 20, 90, 55, 700), "HumidityThread").start();
        new Thread(new SensorWorker(pressBuffer, 990, 1030, 1013, 900), "PressureThread").start();

        uiTimer = new Timer(300, e -> {
            tempPanel.refresh();
            humPanel.refresh();
            pressPanel.refresh();
        });
        uiTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                running = false;
                uiTimer.stop();
            }
        });
    }

    private static class SensorBuffer {
        private final int capacity;
        private final Deque<Double> values = new ArrayDeque<>();

        SensorBuffer(int capacity) {
            this.capacity = capacity;
        }

        public synchronized void add(double value) {
            if (values.size() >= capacity) {
                values.removeFirst();
            }
            values.addLast(value);
        }

        public synchronized List<Double> getSnapshot() {
            return new ArrayList<>(values);
        }
    }

    private class SensorWorker implements Runnable {
        private final SensorBuffer buffer;
        private final double min;
        private final double max;
        private double current;
        private final int delayMs;
        private final Random rand = new Random();

        SensorWorker(SensorBuffer buffer, double min, double max, double startValue, int delayMs) {
            this.buffer = buffer;
            this.min = min;
            this.max = max;
            this.current = startValue;
            this.delayMs = delayMs;
        }

        @Override
        public void run() {
            while (running) {
                double delta = (rand.nextDouble() - 0.5) * (max - min) * 0.1;
                current = Math.max(min, Math.min(max, current + delta));
                buffer.add(current);

                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ignored) {
                }
            }
        }
    }

    private static class SensorPanel extends JPanel {
        private final String name;
        private final String unit;
        private final double min;
        private final double max;
        private final Color color;
        private final SensorBuffer buffer;
        private final JLabel infoLabel;
        private List<Double> snapshot = new ArrayList<>();

        SensorPanel(String name, String unit, double min, double max, Color color, SensorBuffer buffer) {
            this.name = name;
            this.unit = unit;
            this.min = min;
            this.max = max;
            this.color = color;
            this.buffer = buffer;

            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

            infoLabel = new JLabel(name + ": oczekiwanie na dane...");
            infoLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            add(infoLabel, BorderLayout.NORTH);
        }

        public void refresh() {
            snapshot = buffer.getSnapshot();
            if (!snapshot.isEmpty()) {
                double latest = snapshot.get(snapshot.size() - 1);
                double avg = snapshot.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                infoLabel.setText(String.format("%s: %.1f %s   |   Średnia z bufora (%d): %.1f %s",
                        name, latest, unit, snapshot.size(), avg, unit));
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (snapshot.size() < 2) return;

            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(2));

            int padTop = 35;
            int padBottom = 15;
            int padX = 15;
            int chartW = getWidth() - 2 * padX;
            int chartH = getHeight() - padTop - padBottom;

            for (int i = 0; i < snapshot.size() - 1; i++) {
                int x1 = padX + i * chartW / (snapshot.size() - 1);
                int x2 = padX + (i + 1) * chartW / (snapshot.size() - 1);
                int y1 = mapY(snapshot.get(i), padTop, chartH);
                int y2 = mapY(snapshot.get(i + 1), padTop, chartH);
                g2d.drawLine(x1, y1, x2, y2);
            }
        }

        private int mapY(double value, int padTop, int chartH) {
            double ratio = (value - min) / (max - min);
            return padTop + (int) ((1.0 - ratio) * chartH);
        }
    }

}
