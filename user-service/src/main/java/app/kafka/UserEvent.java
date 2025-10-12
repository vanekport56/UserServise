package app.kafka;

import app.dto.UserDto;

public class UserEvent {
    private String operation;
    private String email;

    public UserEvent(String operation, String email) {
        this.operation = operation;
        this.email = email;
    }

    public String getOperation() { return operation; }
    public String getEmail() { return email; }

    public static UserEvent fromDto(UserDto dto, String operation) {
        return new UserEvent(operation, dto.getEmail());
    }
}
