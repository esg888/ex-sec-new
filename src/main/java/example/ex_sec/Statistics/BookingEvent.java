package example.ex_sec.Statistics;

import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;

@Data
public class BookingEvent {
    private Long userId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Instant bookedAt;
}