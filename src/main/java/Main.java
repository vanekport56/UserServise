import controller.UserController;
import service.UserService;
import repository.*;

public class Main {
    public static void main(String[] args) {
        UserService userService = new UserService(new UserRepositoryImpl());
        UserController controller = new UserController(userService);
        controller.run();
    }
}


