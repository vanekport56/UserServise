package app;

import repository.UserRepository;
import repository.UserRepositoryImpl;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;

public class UserApp {

    private static UserRepository userRepository = new UserRepositoryImpl();

    public static void open() {
        JFrame frame = new JFrame("Управление пользователями");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(700, 400);

        String[] columns = {"ID", "Имя", "Email", "Возраст", "Дата создания"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        Runnable refreshTable = () -> {
            tableModel.setRowCount(0);
            List<User> users = userRepository.findAll();
            for (User u : users) {
                tableModel.addRow(new Object[]{
                        u.getId(),
                        u.getName(),
                        u.getEmail(),
                        u.getAge(),
                        u.getCreatedAt()
                });
            }
        };
        refreshTable.run();

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());

        JButton addButton = new JButton("Добавить");
        JButton deleteButton = new JButton("Удалить");
        JButton updateButton = new JButton("Изменить");

        addButton.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Имя:");
            String email = JOptionPane.showInputDialog(frame, "Email:");
            if (name == null || email == null) return;

            if (!email.contains("@")) {
                JOptionPane.showMessageDialog(frame, "Неверный формат email!");
                return;
            }

            boolean emailExists = userRepository.findAll().stream()
                    .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
            if (emailExists) {
                JOptionPane.showMessageDialog(frame, "Этот email уже используется другим пользователем.");
                return;
            }

            String ageStr = JOptionPane.showInputDialog(frame, "Возраст:");
            if (ageStr == null) return;
            Integer age = null;
            try {
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Возраст должен быть числом!");
                return;
            }

            User newUser = new User(name, email, age);
            userRepository.save(newUser);
            refreshTable.run();
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                Long id = (Long) tableModel.getValueAt(selectedRow, 0);
                if (userRepository.delete(id)) {
                    refreshTable.run();
                } else {
                    JOptionPane.showMessageDialog(frame, "Не удалось удалить пользователя");
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Выберите пользователя для удаления");
            }
        });

        updateButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame, "Выберите пользователя для изменения");
                return;
            }

            Long id = (Long) tableModel.getValueAt(selectedRow, 0);
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) return;

            User user = userOpt.get();

            String newName = JOptionPane.showInputDialog(frame, "Новое имя:", user.getName());
            String newEmail = JOptionPane.showInputDialog(frame, "Новый email:", user.getEmail());
            String newAgeStr = JOptionPane.showInputDialog(frame, "Новый возраст:", user.getAge());

            if (newName != null && !newName.isBlank()) user.setName(newName);

            if (newEmail != null && !newEmail.isBlank()) {
                if (!newEmail.contains("@")) {
                    JOptionPane.showMessageDialog(frame, "Неверный формат email!");
                    return;
                }
                boolean emailExists = userRepository.findAll().stream()
                        .anyMatch(u -> u.getEmail().equalsIgnoreCase(newEmail) && !u.getId().equals(user.getId()));
                if (emailExists) {
                    JOptionPane.showMessageDialog(frame, "Этот email уже используется другим пользователем.");
                    return;
                }
                user.setEmail(newEmail);
            }

            if (newAgeStr != null && !newAgeStr.isBlank()) {
                try {
                    user.setAge(Integer.parseInt(newAgeStr));
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Возраст должен быть числом!");
                    return;
                }
            }

            userRepository.update(user);
            refreshTable.run();
        });

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(updateButton);

        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);
        frame.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }
}
