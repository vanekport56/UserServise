package service;

import model.User;
import repository.UserRepository;

public class UserValidator {

    private final UserRepository userRepository;

    public UserValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void validateEmail(String email, Long excludeUserId) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Неверный формат email!");
        }

        boolean emailExists = userRepository.findAll().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email)
                        && (excludeUserId == null || !u.getId().equals(excludeUserId)));

        if (emailExists) {
            throw new IllegalArgumentException("Этот email уже используется другим пользователем.");
        }
    }

    public void validateEmail(String email) {
        validateEmail(email, null);
    }

    public void validateAge(Integer age) {
        if (age == null || age < 0) {
            throw new IllegalArgumentException("Возраст должен быть положительным числом!");
        }
    }

    public void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым!");
        }
    }
}
