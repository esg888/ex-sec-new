package example.ex_sec.Mapper;
import example.ex_sec.DTO.HotelRequest;
import example.ex_sec.DTO.HotelResponse;
import example.ex_sec.Entity.Hotel;
import org.mapstruct.Mapper;
import java.util.List;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HotelMapper {

    @Mapping(target = "idHotel", ignore = true)
    @Mapping(target = "roomsOfHotel", ignore = true)
    Hotel toEntity(HotelRequest req);

    HotelResponse toResponse(Hotel hotel);

    List<HotelResponse> toResponseList(List<Hotel> hotels);
}
