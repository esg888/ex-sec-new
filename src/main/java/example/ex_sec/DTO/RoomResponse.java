package example.ex_sec.DTO;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponse {
    private Long idRoom;
    private String nameRoom;
    private String description;
    private Integer roomNumber;
    private BigDecimal price;
    private Integer maxGuests;
    private List<LocalDate> unavailableDates; // дата заезда и дата выезда;
    private Long hotelId;
}
