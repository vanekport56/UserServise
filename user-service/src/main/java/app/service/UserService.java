package app.service;


import app.dto.UserDto;
import app.kafka.UserEvent;
import app.kafka.UserEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import app.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import app.repository.JpaUserRepository;


import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final JpaUserRepository userRepository;
    private final UserEventProducer userEventProducer;

    public List<UserDto> getAllUsers() {
        log.info("Поиск всех юзеров");
        return userRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public UserDto getUserById(Long id) {
        log.info("Поиск всех юзеров с id "+ id);
        return userRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new RuntimeException("Юзер не нейден"));
    }

    public UserDto createUser(UserDto dto) {
        log.info("Создание пользователя " +dto.getEmail());
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Почта занята");
        }
        User user = toEntity(dto);
        User saved = userRepository.save(user);


        userEventProducer.sendUserEvent(UserEvent.fromDto(toDto(saved), "CREATED"));

        return toDto(saved);
    }

    public UserDto updateUser(Long id, UserDto dto) {
        log.info("Изменение пользователя с айди "+ id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setAge(dto.getAge());
        User updated = userRepository.save(user);

        userEventProducer.sendUserEvent(UserEvent.fromDto(toDto(updated), "UPDATED"));

        return toDto(updated);
    }

    public void deleteUser(Long id) {
        log.info("Удаление полььзователя с айди"+ id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        userRepository.deleteById(id);

        userEventProducer.sendUserEvent(UserEvent.fromDto(toDto(user), "DELETED"));
    }

    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .age(user.getAge())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private User toEntity(UserDto dto) {
        return User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .age(dto.getAge())
                .build();
    }
}