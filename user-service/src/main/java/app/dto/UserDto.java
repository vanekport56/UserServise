package app.dto;

import jakarta.validation.constraints.*;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private Long id;

    @NotBlank(message = "Имя не может быть пустым")
    @Size(min = 2, max = 100, message = "Вы ввели некорректное имя")
    private String name;

    @NotBlank(message = "Почта не может бытьь пустой")
    @Email(message = "Не верный формат почты")
    private String email;

    @Min(value = 0, message = "Вы слишком мал для этого сервиса")
    @Max(value = 120, message = "Вы слишком стар для этого сервиса")
    private Integer age;

    private LocalDateTime createdAt;
}
