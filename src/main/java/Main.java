import controller.UserController;
import service.UserService;
import repository.*;
import until.HibernateUtil;

public class Main {
    public static void main(String[] args) {
        UserRepositoryImpl userRepository = new UserRepositoryImpl(HibernateUtil.getSessionFactory());

        UserService userService = new UserService(userRepository);
        UserController controller = new UserController(userService);
        controller.run();
    }
}



