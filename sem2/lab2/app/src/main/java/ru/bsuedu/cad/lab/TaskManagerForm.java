package ru.bsuedu.cad.lab;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class TaskManagerForm extends JFrame {

    private JList<String> taskList;
    private DefaultListModel<String> taskListModel;
    private String authHeader;

    // Поля для добавления новой задачи
    private JTextField titleField;
    private JTextField descriptionField;

    // Список для хранения ID задач, чтобы знать, какую удалять
    private java.util.List<Long> taskIds = new java.util.ArrayList<>();

    public TaskManagerForm(String authHeader) {
        this.authHeader = authHeader;
        setTitle("Task Manager Client");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Центральная часть: Список задач ---
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        add(new JScrollPane(taskList), BorderLayout.CENTER);

        // --- Нижняя часть: Панель управления ---
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

        // 1. Панель добавления задачи
        JPanel addPanel = new JPanel(new FlowLayout());
        titleField = new JTextField(10);
        descriptionField = new JTextField(10);
        JButton addButton = new JButton("Добавить задачу");

        addPanel.add(new JLabel("Название:"));
        addPanel.add(titleField);
        addPanel.add(new JLabel("Описание:"));
        addPanel.add(descriptionField);
        addPanel.add(addButton);
        controlPanel.add(addPanel);

        // 2. Панель кнопок (Обновить, Удалить)
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Обновить задачи");
        JButton deleteButton = new JButton("Удалить выбранную");
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        controlPanel.add(buttonPanel);

        add(controlPanel, BorderLayout.SOUTH);

        // --- Обработчики событий ---

        // Загрузка при старте
        loadTasks();

        // Кнопка обновления
        refreshButton.addActionListener(e -> loadTasks());

        // Кнопка добавления
        addButton.addActionListener(e -> {
            String title = titleField.getText();
            String desc = descriptionField.getText();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите название задачи!");
                return;
            }
            addTask(title, desc);
        });

        // Кнопка удаления
        deleteButton.addActionListener(e -> {
            int selectedIndex = taskList.getSelectedIndex();
            if (selectedIndex == -1) {
                JOptionPane.showMessageDialog(this, "Выберите задачу для удаления!");
                return;
            }
            Long taskId = taskIds.get(selectedIndex);
            deleteTask(taskId);
        });
    }

    // --- Метод загрузки задач ---
    private void loadTasks() {
        try {
            URL url = new URL("http://localhost:8080/api");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder jsonResponse = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    jsonResponse.append(inputLine);
                }
                in.close();
                parseJson(jsonResponse.toString());
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка загрузки задач. Проверьте логин/пароль.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Сервер не запущен или недоступен!");
        }
    }

    // --- Метод добавления задачи ---
    private void addTask(String title, String desc) {
        try {
            URL url = new URL("http://localhost:8080/addTask");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);
            conn.setDoOutput(true);

            // Формируем данные для отправки (как из HTML-формы)
            String postData = "title=" + URLEncoder.encode(title, StandardCharsets.UTF_8) +
                    "&description=" + URLEncoder.encode(desc, StandardCharsets.UTF_8);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = postData.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 302) { // Spring часто возвращает 302 при redirect
                titleField.setText("");
                descriptionField.setText("");
                loadTasks(); // Обновляем список
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка добавления задачи. Код: " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Метод удаления задачи ---
    private void deleteTask(Long id) {
        try {
            URL url = new URL("http://localhost:8080/deleteTask/" + id);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 302) {
                loadTasks(); // Обновляем список после удаления
            } else if (responseCode == 403) {
                JOptionPane.showMessageDialog(this, "У вас нет прав на удаление (нужна роль MODERATOR)!");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка удаления. Код: " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Парсинг JSON ---
    private void parseJson(String json) {
        taskListModel.clear();
        taskIds.clear(); // Очищаем список ID

        json = json.trim();
        if (json.startsWith("[")) json = json.substring(1, json.length() - 1);
        if (json.isEmpty()) return;

        String[] tasks = json.split("\\},\\{");
        int i = 1;
        for (String task : tasks) {
            task = task.replace("{", "").replace("}", "").replace("\"", "");
            String title = "";
            String description = "";
            String status = "Pending";
            Long id = null;

            for (String field : task.split(",")) {
                String[] keyValue = field.split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim();
                    String value = keyValue[1].trim();
                    if (key.equals("id")) id = Long.parseLong(value);
                    if (key.equals("title")) title = value;
                    if (key.equals("description")) description = value;
                    if (key.equals("completed") && value.equals("true")) status = "Completed";
                }
            }
            if (id != null) {
                taskIds.add(id);
                taskListModel.addElement(i++ + ". " + title + " | " + description + " [" + status + "]");
            }
        }
    }
}