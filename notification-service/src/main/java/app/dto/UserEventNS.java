package app.dto;

public class UserEventNS {
    private String operation;
    private String email;

    public UserEventNS() {} // нужно для Jackson

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
