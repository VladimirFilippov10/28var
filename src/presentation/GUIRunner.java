package presentation;

import application.LabService;
import domain.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;

public class GUIRunner {
    private static LabService service;

    public static void run() {
        service = new LabService();
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new LabFrame().setVisible(true);
        });
    }

    static class LabFrame extends JFrame {
        private JTextArea outputArea;

        public LabFrame() {
            super("Система учёта реактивов");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(1100, 700);
            setLocationRelativeTo(null);

            JPanel buttonPanel = new JPanel();
            buttonPanel.setLayout(new GridLayout(0, 1, 5, 5));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            String[] taskNames = {
                "Задание 1", "Задание 2", "Задание 3", "Задание 4", "Задание 5",
                "Задание 6", "Задание 7", "Задание 8", "Задание 9", "Задание 10",
                "ВСЕ ЗАДАНИЯ", "Очистить"
            };

            for (String name : taskNames) {
                JButton btn = new JButton(name);
                btn.setFont(new Font("SansSerif", Font.BOLD, 13));
                if (name.equals("ВСЕ ЗАДАНИЯ")) btn.setBackground(new Color(200, 255, 200));
                else if (name.equals("Очистить")) btn.setBackground(new Color(255, 220, 220));
                btn.addActionListener(e -> runTask(name));
                buttonPanel.add(btn);
            }

            outputArea = new JTextArea();
            outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
            outputArea.setEditable(false);
            JScrollPane scroll = new JScrollPane(outputArea);
            scroll.setBorder(BorderFactory.createTitledBorder("Результат"));

            setLayout(new BorderLayout());
            add(buttonPanel, BorderLayout.WEST);
            add(scroll, BorderLayout.CENTER);

            outputArea.setText("Добро пожаловать! Нажмите на задание слева.\n");
        }

        private void runTask(String taskName) {
            if (taskName.equals("Очистить")) { outputArea.setText(""); return; }
            outputArea.setText("Выполняется...");
            new Thread(() -> {
                String result;
                switch (taskName) {
                    case "Задание 1": result = service.task1(); break;
                    case "Задание 2": result = service.task2(); break;
                    case "Задание 3": result = service.task3(); break;
                    case "Задание 4": result = service.task4(); break;
                    case "Задание 5": result = service.task5(); break;
                    case "Задание 6": result = service.task6(); break;
                    case "Задание 7": result = service.task7(); break;
                    case "Задание 8": result = service.task8(); break;
                    case "Задание 9": result = service.task9(); break;
                    case "Задание 10": result = service.task10(); break;
                    case "ВСЕ ЗАДАНИЯ": result = service.allTasks(); break;
                    default: result = "Неизвестное задание";
                }
                SwingUtilities.invokeLater(() -> outputArea.setText(result));
            }).start();
        }
    }
}
