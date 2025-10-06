package repository;

import lombok.extern.slf4j.Slf4j;
import model.User;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserRepositoryImplIT {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15.4")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private UserRepositoryImpl userRepository;

    @BeforeAll
    void setup() {
        String jdbcUrl = postgres.getJdbcUrl().split("\\?")[0];
        String username = postgres.getUsername();
        String password = postgres.getPassword();

        userRepository = new UserRepositoryImpl(jdbcUrl, username, password);
        log.info("UserRepository инициализирован");
    }

    @BeforeEach
    void cleanDb() {
        List<User> users = userRepository.findAll();
        if (!users.isEmpty()) {
            log.info("Очистка базы, найдено {} пользователей", users.size());
            users.forEach(user -> userRepository.delete(user.getId()));
        }
    }

    private String uniqueEmail(String prefix) {
        return prefix + "+" + System.nanoTime() + "@test.com";
    }

    @Test
    void testSaveAndFindAll() {
        User user = new User("Ivan", uniqueEmail("ivan"), 25);
        userRepository.save(user);
        log.info("Создан пользователь: {} ({})", user.getName(), user.getEmail());

        List<User> users = userRepository.findAll();
        assertEquals(1, users.size());
        assertEquals("Ivan", users.get(0).getName());
        log.info("Проверка findAll пройдена, пользователей в базе: {}", users.size());
    }

    @Test
    void testFindById() {
        User user = new User("Olga", uniqueEmail("olga"), 30);
        userRepository.save(user);

        Long id = userRepository.findAll().get(0).getId();
        Optional<User> found = userRepository.findById(id);

        assertTrue(found.isPresent());
        assertEquals("Olga", found.get().getName());
        log.info("Пользователь найден по ID {}: {}", id, found.get().getName());
    }

    @Test
    void testUpdateUser() {
        User user = new User("Max", uniqueEmail("max"), 22);
        userRepository.save(user);

        User saved = userRepository.findAll().get(0);
        saved.setName("Maxim");
        saved.setEmail(uniqueEmail("maxim"));
        saved.setAge(23);
        userRepository.update(saved);

        Optional<User> updated = userRepository.findById(saved.getId());
        assertTrue(updated.isPresent());
        assertEquals("Maxim", updated.get().getName());
        assertEquals(23, updated.get().getAge());
        log.info("Пользователь обновлён: {} ({}, {} лет)", saved.getName(), saved.getEmail(), saved.getAge());
    }

    @Test
    void testDeleteUser() {
        User user = new User("Dima", uniqueEmail("dima"), 28);
        userRepository.save(user);

        User saved = userRepository.findAll().get(0);
        Long id = saved.getId();
        userRepository.delete(id);

        Optional<User> found = userRepository.findById(id);
        assertTrue(found.isEmpty());
        log.info("Пользователь удалён, ID: {}", id);
    }
}
