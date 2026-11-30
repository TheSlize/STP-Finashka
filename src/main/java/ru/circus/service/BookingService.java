package ru.circus.service;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.circus.model.AppUser;
import ru.circus.model.Booking;
import ru.circus.model.BookingStatus;
import ru.circus.model.Performance;
import ru.circus.repository.BookingRepository;
import ru.circus.repository.PerformanceRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private static final int MAX_SEATS = 10;

    private final BookingRepository repository;
    private final PerformanceRepository performanceRepository;

    public BookingService(BookingRepository repository, PerformanceRepository performanceRepository) {
        this.repository = repository;
        this.performanceRepository = performanceRepository;
    }

    @Transactional(readOnly = true)
    public List<Booking> search(BookingCriteria c, String ownerUsername) {
        Specification<Booking> spec = Specification.allOf(
                Specs.contains("performance.title", c.getPerformance()),
                Specs.contains("visitor.fullName", c.getVisitor()),
                Specs.equal("status", c.getStatus()),
                Specs.equal("visitor.username", ownerUsername));
        return repository.findAll(spec, c.toSort());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Booking book(Long performanceId, AppUser visitor, int seats) {
        Performance performance = performanceRepository.findForUpdate(performanceId)
                .orElseThrow(() -> new NotFoundException("Представление с ID " + performanceId + " не найдено"));
        if (seats < 1 || seats > MAX_SEATS) {
            throw new OperationException("За один раз можно забронировать от 1 до " + MAX_SEATS + " мест.");
        }
        if (performance.isStarted()) {
            throw new OperationException("Представление уже началось. Выберите другую дату.");
        }
        long free = performance.getSeats()
                - repository.sumSeatsByStatusNot(performanceId, BookingStatus.CANCELLED);
        if (seats > free) {
            throw new OperationException("Свободных мест осталось: " + free
                    + ". Уменьшите количество или выберите другую дату.");
        }
        return repository.save(new Booking(visitor, performance, seats, LocalDateTime.now()));
    }

    @Transactional
    public void pay(Long id) {
        Booking booking = find(id);
        if (booking.getStatus() != BookingStatus.NEW) {
            throw new OperationException("Оплатить можно только бронь, которая ожидает оплаты.");
        }
        checkNotStarted(booking);
        booking.pay(LocalDateTime.now());
    }

    @Transactional
    public void cancel(Long id, String ownerUsername) {
        Booking booking = find(id);
        if (ownerUsername != null && !booking.getVisitor().getUsername().equals(ownerUsername)) {
            throw notFound(id);
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new OperationException("Бронь уже отменена.");
        }
        checkNotStarted(booking);
        booking.cancel();
    }

    private static void checkNotStarted(Booking booking) {
        if (booking.getPerformance().isStarted()) {
            throw new OperationException("Представление уже началось, изменить бронь нельзя.");
        }
    }

    private Booking find(Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    private static NotFoundException notFound(Long id) {
        return new NotFoundException("Бронь с ID " + id + " не найдена");
    }
}
