package example.ex_sec.Service;

import example.ex_sec.DTO.BookingRequest;
import example.ex_sec.DTO.BookingResponse;
import example.ex_sec.Entity.Booking;
import example.ex_sec.Entity.Room;
import example.ex_sec.Entity.UserEntity;
import example.ex_sec.Exception.BookingConflictException;
import example.ex_sec.Mapper.BookingMapper;
import example.ex_sec.Repo.BookingRepository;
import example.ex_sec.Repo.RoomRepository;
import example.ex_sec.Repo.UserRepository;
import example.ex_sec.Statistics.BookingEvent;
import example.ex_sec.Statistics.StatisticsKafkaProducer;
import example.ex_sec.Utils.DateUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final StatisticsKafkaProducer statisticsKafkaProducer;

    public BookingResponse createBooking(BookingRequest request) {
        validateDates(request.getCheckIn(), request.getCheckOut());

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id " + request.getRoomId()));

        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id " + request.getUserId()));

        List<LocalDate> bookingDates = DateUtils.getDatesBetween(request.getCheckIn(), request.getCheckOut());

        checkDateAvailability(room, bookingDates);

        checkBookingOverlap(null, room.getIdRoom(), request.getCheckIn(), request.getCheckOut());

        Booking booking = bookingMapper.toEntity(request, room, user);
        Booking saved = bookingRepository.save(booking);
        updateRoomUnavailableDates(room, bookingDates, true);
        BookingEvent event = new BookingEvent();
        event.setUserId(request.getUserId());
        event.setCheckIn(request.getCheckIn());
        event.setCheckOut(request.getCheckOut());
        event.setBookedAt(Instant.now());
        statisticsKafkaProducer.sendBookingEvent(event);
        return bookingMapper.toResponse(saved);
    }

    private void checkDateAvailability(Room room, List<LocalDate> requestedDates) {
        Set<LocalDate> unavailableDates = new HashSet<>(room.getUnavailableDates());

        for (LocalDate date : requestedDates) {
            if (unavailableDates.contains(date)) {
                throw new BookingConflictException("Бронь невозможна. Комната недоступна на дату: " + date);
            }
        }
    }

    private void checkBookingOverlap(Long bookingIdToExclude, Long roomId, LocalDate checkIn, LocalDate checkOut) {
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(roomId, checkIn, checkOut, bookingIdToExclude);
        if (!overlappingBookings.isEmpty()) {
            throw new BookingConflictException("Бронь невозможна. Выбранные даты пересекаются с существующим бронированием для этой комнаты");
        }
    }

    public BookingResponse updateBooking(Long idBooking, BookingRequest request) {
        validateDates(request.getCheckIn(), request.getCheckOut());

        Booking existingBooking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id " + idBooking));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id " + request.getRoomId()));

        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id " + request.getUserId()));

        checkBookingOverlap(idBooking, room.getIdRoom(), request.getCheckIn(), request.getCheckOut());

        List<LocalDate> oldBookingDates = DateUtils.getDatesBetween(
                existingBooking.getCheckIn(), existingBooking.getCheckOut());
        updateRoomUnavailableDates(existingBooking.getRoomBooking(), oldBookingDates, false);

        List<LocalDate> newBookingDates = DateUtils.getDatesBetween(request.getCheckIn(), request.getCheckOut());

        checkDateAvailability(room, newBookingDates);

        existingBooking.setCheckIn(request.getCheckIn());
        existingBooking.setCheckOut(request.getCheckOut());
        existingBooking.setRoomBooking(room);
        existingBooking.setUserEntity(user);

        Booking updated = bookingRepository.save(existingBooking);

        updateRoomUnavailableDates(room, newBookingDates, true);

        return bookingMapper.toResponse(updated);
    }

    public void deleteBooking(Long idBooking) {
        Booking booking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id " + idBooking));

        List<LocalDate> bookingDates = DateUtils.getDatesBetween(
                booking.getCheckIn(), booking.getCheckOut());
        updateRoomUnavailableDates(booking.getRoomBooking(), bookingDates, false);

        bookingRepository.delete(booking);
    }

    private void updateRoomUnavailableDates(Room room, List<LocalDate> dates, boolean addDates) {
        if (addDates) {
            Set<LocalDate> currentDates = new HashSet<>(room.getUnavailableDates());
            currentDates.addAll(dates);
            room.setUnavailableDates(new ArrayList<>(currentDates));
        } else {
            List<LocalDate> updatedDates = new ArrayList<>(room.getUnavailableDates());
            updatedDates.removeAll(dates);
            room.setUnavailableDates(updatedDates);
        }
        roomRepository.save(room);
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date must be before or equal to check-out date and not in the past");
        }
    }

    public BookingResponse getBookingById(Long idBooking) {
        Booking booking = bookingRepository.findById(idBooking)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with id " + idBooking));
        return bookingMapper.toResponse(booking);
    }

    public List<BookingResponse> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();
        return bookingMapper.toResponseList(bookings);
    }
}