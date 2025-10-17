package example.ex_sec.Entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class RoomFilter {
    private Long idRoom;
    private String nameRoom;
    private String description;
    private Integer roomNumber;
    private BigDecimal price;
    private BigDecimal priceFrom;
    private BigDecimal priceTo;
    private Integer maxGuests;
    private Long hotelId;
    private LocalDate checkIn;
    private LocalDate checkOut;
}
