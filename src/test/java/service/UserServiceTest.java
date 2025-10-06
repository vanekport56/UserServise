package service;

import lombok.extern.slf4j.Slf4j;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Slf4j
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
        log.info("Mockito mocks инициализированы");
    }

    @Test
    void testCreateUser_Success() {
        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn("John", "john@test.com", "30");
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);

        userService.createUser(scanner);
        log.info("Создание пользователя прошло успешно");

        verify(userRepository, times(1)).save(any(User.class));
    }


    @Test
    void testListUsers() {
        when(userRepository.findAll()).thenReturn(List.of(new User("Alice", "a@a.com", 20)));

        assertDoesNotThrow(userService::listUsers);
        log.info("Список пользователей получен");
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void testGetUser_Found() {
        User user = new User("Bob", "b@b.com", 25);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn("1");

        assertDoesNotThrow(() -> userService.getUser(scanner));
        log.info("Пользователь найден по ID 1: {}", user.getName());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void testGetUser_NotFound() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn("2");

        assertDoesNotThrow(() -> userService.getUser(scanner));
        log.warn("Пользователь с ID 2 не найден");
        verify(userRepository, times(1)).findById(2L);
    }

    @Test
    void testUpdateUser_Success() {
        User user = new User("Max", "max@test.com", 22);
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn("1", "Maxim", "maxim@test.com", "23");

        assertDoesNotThrow(() -> userService.updateUser(scanner));
        log.info("Пользователь обновлён: {} -> {}", user.getName(), "Maxim");
        verify(userRepository, times(1)).update(any(User.class));
    }

    @Test
    void testDeleteUser_Success() {
        when(userRepository.delete(1L)).thenReturn(true);

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn("1");

        assertDoesNotThrow(() -> userService.deleteUser(scanner));
        log.info("Пользователь с ID 1 успешно удалён");
        verify(userRepository, times(1)).delete(1L);
    }

    @Test
    void testDeleteUser_NotFound() {
        when(userRepository.delete(1L)).thenReturn(false);

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn("1");

        assertDoesNotThrow(() -> userService.deleteUser(scanner));
        log.warn("Пользователь с ID 1 не найден для удаления");
        verify(userRepository, times(1)).delete(1L);
    }
}
