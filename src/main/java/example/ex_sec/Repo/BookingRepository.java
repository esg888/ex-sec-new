package example.ex_sec.Repo;

import example.ex_sec.Entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b WHERE b.roomBooking.idRoom = :roomId " +
            "AND (:bookingIdToExclude IS NULL OR b.idBooking != :bookingIdToExclude) " +
            "AND ((b.checkIn BETWEEN :checkIn AND :checkOut) OR " +
            "(b.checkOut BETWEEN :checkIn AND :checkOut) OR " +
            "(b.checkIn <= :checkIn AND b.checkOut >= :checkOut))")
    List<Booking> findOverlappingBookings(@Param("roomId") Long roomId,
                                          @Param("checkIn") LocalDate checkIn,
                                          @Param("checkOut") LocalDate checkOut,
                                          @Param("bookingIdToExclude") Long bookingIdToExclude);
}