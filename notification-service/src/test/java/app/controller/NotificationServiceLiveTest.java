package app.controller;

import app.dto.UserEventNS;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"user-events"})
class NotificationServiceLiveTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    void whenUserCreated_thenEmailSentLive() throws Exception {
        UserEventNS event = new UserEventNS();
        event.setEmail("testuser@mail.com");
        event.setOperation("CREATE");

        kafkaTemplate.send("user-events", new ObjectMapper().writeValueAsString(event));

        Thread.sleep(5000);

        System.out.println("Письмо должно быть доставлено на testuser@mail.com (лежит на ящике MailDe)");
    }
}
