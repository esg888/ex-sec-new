package example.ex_sec.DTO;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {
    private Long id;        // соответствие idBooking
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Long roomId;
    private Long userId;
}