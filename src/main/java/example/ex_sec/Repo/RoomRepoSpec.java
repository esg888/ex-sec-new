package example.ex_sec.Repo;
import example.ex_sec.DTO.RoomResponse;
import example.ex_sec.Entity.RoomFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RoomRepoSpec {
    Page<RoomResponse> findRooms(RoomFilter filter, Pageable pageable);
}