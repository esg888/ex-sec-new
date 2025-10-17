package example.ex_sec.Statistics;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatisticsKafkaConsumer {

    private final StatisticsEventRepository statisticsEventRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "registration-statistics", groupId = "statistics-consumer")
    public void consumeRegistration(RegistrationEvent event) throws Exception {
        StatisticsEventDocument doc = new StatisticsEventDocument();
        doc.setEventType("REGISTRATION");
        doc.setPayloadJson(objectMapper.writeValueAsString(event));
        doc.setUserId(event.getUserId());
        doc.setCreatedAt(event.getRegisteredAt().toString());
        statisticsEventRepository.save(doc);
    }

    @KafkaListener(topics = "booking-statistics", groupId = "statistics-consumer")
    public void consumeBooking(BookingEvent event) throws Exception {
        StatisticsEventDocument doc = new StatisticsEventDocument();
        doc.setEventType("BOOKING");
        doc.setPayloadJson(objectMapper.writeValueAsString(event));
        doc.setUserId(event.getUserId());
        doc.setCreatedAt(event.getBookedAt().toString());
        statisticsEventRepository.save(doc);
    }
}