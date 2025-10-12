package app.kafka;


import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import app.dto.UserEventNS;
import app.service.EmailService;
@Slf4j
@Component
public class UserEventConsumer {


    private final EmailService emailService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserEventConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void consume(String message) {
        try {
            UserEventNS event = objectMapper.readValue(message, UserEventNS.class);
            String text;

            switch (event.getOperation().toUpperCase()) {
                case "CREATE" -> text = "Здравствуйте! Ваш аккаунт на сайте был успешно создан.";
                case "DELETE" -> text = "Здравствуйте! Ваш аккаунт был удалён.";
                default -> text = "Операция неизвестна.";
            }

            emailService.sendEmail(event.getEmail(), "Уведомление", text);
        } catch (Exception e) {
            log.error("Ошибка при обработке события: {}", message, e);
        }
    }
}

