package example.ex_sec.Entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@Entity
@Table(name = "hotels", uniqueConstraints = {
        @UniqueConstraint(columnNames = "name_hotel", name = "unique_hotel_name")
})
public class Hotel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHotel;

    @Column(nullable = false, length = 255)
    private String nameHotel;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(name = "distance_from_center", nullable = false)
    private Double distanceFromCenter;

    @Column(nullable = false)
    private Double rating; // 1-5

    @Column(name = "number_of_ratings", nullable = false)
    private Integer numberOfRatings;

    @OneToMany(mappedBy = "hotelByRoom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Room> roomsOfHotel = new ArrayList<>();
}