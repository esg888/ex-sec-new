package example.ex_sec.Repo;

import example.ex_sec.Entity.Hotel;
import example.ex_sec.Entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long>, JpaSpecificationExecutor<Room> {

    @Query("SELECT r FROM Room r WHERE r.idRoom = :roomId AND " +
            "NOT EXISTS (SELECT b FROM Booking b WHERE b.roomBooking = r AND " +
            "b.checkIn <= :checkOut AND b.checkOut >= :checkIn)")
    Optional<Room> findAvailableRoomByIdAndDates(@Param("roomId") Long roomId,
                                                 @Param("checkIn") LocalDate checkIn,
                                                 @Param("checkOut") LocalDate checkOut);
}
