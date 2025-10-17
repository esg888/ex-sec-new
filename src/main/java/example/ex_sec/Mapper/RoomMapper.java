package example.ex_sec.Mapper;
import example.ex_sec.DTO.RoomRequest;
import example.ex_sec.DTO.RoomResponse;
import example.ex_sec.Entity.Hotel;
import example.ex_sec.Entity.Room;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    @Mapping(target = "idRoom", ignore = true)
    @Mapping(target = "hotelByRoom", source = "hotel")
    @Mapping(target = "bookingsOfRooms", ignore = true)
    Room toEntity(RoomRequest dto, Hotel hotel);

    @Mapping(target = "idRoom", ignore = true)
    @Mapping(target = "bookingsOfRooms", ignore = true)
    @Mapping(target = "hotelByRoom", ignore = true)
    Room toEntity(RoomRequest dto);

    @Mapping(source = "idRoom", target = "idRoom")
    @Mapping(source = "nameRoom", target = "nameRoom")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "roomNumber", target = "roomNumber")
    @Mapping(source = "price", target = "price")
    @Mapping(source = "maxGuests", target = "maxGuests")
    @Mapping(source = "unavailableDates", target = "unavailableDates")
    @Mapping(source = "hotelByRoom.idHotel", target = "hotelId")
    RoomResponse toResponse(Room room);
    List<RoomResponse> toResponseList(List<Room> rooms);
}
