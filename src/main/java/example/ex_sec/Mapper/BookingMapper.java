package example.ex_sec.Mapper;

import example.ex_sec.DTO.BookingRequest;
import example.ex_sec.DTO.BookingResponse;
import example.ex_sec.Entity.Booking;
import example.ex_sec.Entity.Room;
import example.ex_sec.Entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    // Преобразование запроса в сущность Booking
    @Mapping(target = "idBooking", ignore = true)
    @Mapping(target = "checkIn", source = "dto.checkIn")
    @Mapping(target = "checkOut", source = "dto.checkOut")
    @Mapping(target = "roomBooking", source = "room")
    @Mapping(target = "userEntity", source = "user")
    Booking toEntity(BookingRequest dto, Room room, UserEntity user);

    // Преобразование сущности Booking в ответ
    @Mapping(source = "idBooking", target = "id")
    @Mapping(source = "checkIn", target = "checkIn")
    @Mapping(source = "checkOut", target = "checkOut")
    @Mapping(source = "roomBooking.idRoom", target = "roomId")
    @Mapping(source = "userEntity.id", target = "userId")
    BookingResponse toResponse(Booking booking);

    List<BookingResponse> toResponseList(List<Booking> bookings);
}
