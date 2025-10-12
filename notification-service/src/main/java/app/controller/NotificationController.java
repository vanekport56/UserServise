package app.controller;


import org.springframework.web.bind.annotation.*;
import app.service.EmailService;

@RestController
@RequestMapping("/api/notify")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping
    public String sendNotification(@RequestParam String email, @RequestParam String message) {
        emailService.sendEmail(email, "Уведомление", message);
        return "Отправлено на " + email;
    }
}