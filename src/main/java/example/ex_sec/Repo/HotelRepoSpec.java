package example.ex_sec.Repo;

import example.ex_sec.DTO.HotelResponse;
import example.ex_sec.Entity.Hotel;
import example.ex_sec.Entity.HotelFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface HotelRepoSpec {
    Page<HotelResponse> findHotels(HotelFilter filter, Pageable pageable);
}