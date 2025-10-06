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
        log.info("Mockito инициализирован");
    }

    @Test
    void testCreateUser_Success() {
        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn("Ivan", "vanekport65@gmail.com", "25");
        when(userRepository.existsByEmail("vanekport65@gmail.com")).thenReturn(false);

        userService.createUser(scanner);

        verify(userRepository, times(1)).save(any(User.class));
    }


    @Test
    void testListUsers() {
        when(userRepository.findAll()).thenReturn(List.of(new User("Ivan", "vanekport65@gmail.com", 25)));

        assertDoesNotThrow(userService::listUsers);
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void testGetUser_Found() {
        Long id = 2L;
        User user = new User("Ivan", "vanekport65@gmail.com", 25);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn(id.toString());

        assertDoesNotThrow(() -> userService.getUser(scanner));
        verify(userRepository, times(1)).findById(id);
    }

    @Test
    void testGetUser_NotFound() {
        Long id = 2L;
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn(id.toString());

        assertDoesNotThrow(() -> userService.getUser(scanner));
        log.warn("Пользователь с ID "+id.toString()+" не найден");
        verify(userRepository, times(1)).findById(id);
    }

    @Test
    void testUpdateUser_Success() {
        Long id = 1L;
        User user = new User("Ivan", "vanekport65@gmail.com", 25);
        user.setId(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn(id.toString(), "Ivan", "vanekport65@gmail.com", "25");

        assertDoesNotThrow(() -> userService.updateUser(scanner));
        verify(userRepository, times(1)).update(any(User.class));
    }

    @Test
    void testDeleteUser_Success() {
        Long id = 1L;
        when(userRepository.delete(id)).thenReturn(true);

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn(id.toString());

        assertDoesNotThrow(() -> userService.deleteUser(scanner));
        verify(userRepository, times(1)).delete(id);
    }

    @Test
    void testDeleteUser_NotFound() {
        Long id = 1L;
        when(userRepository.delete(id)).thenReturn(false);

        Scanner scanner = mock(Scanner.class);
        when(scanner.nextLine()).thenReturn(id.toString());

        assertDoesNotThrow(() -> userService.deleteUser(scanner));
        verify(userRepository, times(1)).delete(id);
    }
}
