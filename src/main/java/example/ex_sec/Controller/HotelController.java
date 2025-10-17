package example.ex_sec.Controller;
import example.ex_sec.DTO.HotelRequest;
import example.ex_sec.DTO.HotelResponse;
import example.ex_sec.DTO.UpdateRatingRequest;
import example.ex_sec.Entity.Hotel;
import example.ex_sec.Entity.HotelFilter;
import example.ex_sec.Mapper.HotelMapper;
import example.ex_sec.Service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    private final HotelMapper hotelMapper;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<List<HotelResponse>> getAllHotels() {
        List<HotelResponse> hotels = hotelService.getAllHotels();
        return ResponseEntity.ok(hotels);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<HotelResponse> getHotelById(@PathVariable Long id) {
        HotelResponse hotel = hotelService.getHotelById(id);
        return hotel != null ? ResponseEntity.ok(hotel) : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HotelResponse> createHotel(@RequestBody HotelRequest hotelRequest) {
        HotelResponse createdHotel = hotelService.createHotel(hotelRequest);
        return new ResponseEntity<>(createdHotel, HttpStatus.CREATED);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HotelResponse> updateHotel(@PathVariable("id") Long id, @RequestBody HotelRequest hotelRequest) {
        HotelResponse updatedHotel = hotelService.updateHotel(id, hotelRequest);
        return updatedHotel != null
                ? new ResponseEntity<>(updatedHotel, HttpStatus.OK)
                : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteHotel(@PathVariable("id") Long id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/rating")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<HotelResponse> updateRating(
            @PathVariable("id") Long id,  // Явно указываем имя параметра
            @RequestBody UpdateRatingRequest request) {

        try {
            Hotel hotel = hotelService.updateRating(id, request.getNewMark());
            HotelResponse response = hotelMapper.toResponse(hotel);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/filter")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Page<HotelResponse> getHotels(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "idHotel", required = false) Long idHotel,
            @RequestParam(value = "nameHotel", required = false) String nameHotel,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "distanceFromCenter", required = false) Double distanceFromCenter,
            @RequestParam(value = "rating", required = false) Double rating,
            @RequestParam(value = "numberOfRatings", required = false) Integer numberOfRatings
    ) {
        HotelFilter filter = new HotelFilter(idHotel, nameHotel, title, city, address, distanceFromCenter, rating, numberOfRatings);
        Pageable pageable = PageRequest.of(page, size);
        return hotelService.findHotels(filter, pageable);
    }
}

