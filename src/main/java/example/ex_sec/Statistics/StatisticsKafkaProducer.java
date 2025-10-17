package example.ex_sec.Statistics;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatisticsKafkaProducer {
    private static final String BOOKING_TOPIC = "booking-statistics";
    private final KafkaTemplate<String, RegistrationEvent> kafkaTemplate;
    private static final String REGISTRATION_TOPIC = "registration-statistics";
    private final KafkaTemplate<String, BookingEvent> kafkaTemplateBooking;

      public void sendBookingEvent(BookingEvent event) {
          kafkaTemplateBooking.send(BOOKING_TOPIC, event);
    }

    public void sendRegistrationEvent(RegistrationEvent event) {
        kafkaTemplate.send(REGISTRATION_TOPIC, event);
    }
}