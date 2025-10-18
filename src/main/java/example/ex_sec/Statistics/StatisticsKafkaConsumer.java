package example.ex_sec.Statistics;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class StatisticsKafkaConsumer {

    private final StatisticsEventRepository statisticsEventRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "registration-statistics", groupId = "statistics-consumer")
    public void consumeRegistration(String message) {
        try {
            log.info("Received registration message: {}", message);

            RegistrationEvent event = objectMapper.readValue(message, RegistrationEvent.class);
            StatisticsEventDocument doc = new StatisticsEventDocument();
            doc.setEventType("REGISTRATION");
            doc.setPayloadJson(message); // сохраняем оригинальное сообщение
            doc.setUserId(event.getUserId());
            doc.setCreatedAt(event.getRegisteredAt() != null ?
                    event.getRegisteredAt().toString() : Instant.now().toString());

            statisticsEventRepository.save(doc);
            log.info("Successfully saved registration event for user: {}", event.getUserId());

        } catch (Exception e) {
            log.error("Error processing registration message: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "booking-statistics", groupId = "statistics-consumer")
    public void consumeBooking(String message) {
        try {
            log.info("Received booking message: {}", message);

            BookingEvent event = objectMapper.readValue(message, BookingEvent.class);
            StatisticsEventDocument doc = new StatisticsEventDocument();
            doc.setEventType("BOOKING");
            doc.setPayloadJson(message);
            doc.setUserId(event.getUserId());
            doc.setCreatedAt(event.getBookedAt() != null ?
                    event.getBookedAt().toString() : Instant.now().toString());

            statisticsEventRepository.save(doc);
            log.info("Successfully saved booking event for user: {}", event.getUserId());

        } catch (Exception e) {
            log.error("Error processing booking message: {}", e.getMessage(), e);
        }
    }
}