package ru.circus.service;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.circus.dto.PerformanceForm;
import ru.circus.model.Act;
import ru.circus.model.BookingStatus;
import ru.circus.model.Performance;
import ru.circus.repository.ActRepository;
import ru.circus.repository.BookingRepository;
import ru.circus.repository.PerformanceRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class PerformanceService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final PerformanceRepository repository;
    private final ActRepository actRepository;
    private final BookingRepository bookingRepository;

    public PerformanceService(PerformanceRepository repository, ActRepository actRepository,
                              BookingRepository bookingRepository) {
        this.repository = repository;
        this.actRepository = actRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<Performance> search(PerformanceCriteria c) {
        LocalDate from = c.getDateFrom();
        LocalDate to = c.getDateTo();
        Specification<Performance> spec = Specification.allOf(
                Specs.contains("title", c.getTitle()),
                Specs.itemContains(Performance.class, "acts", "title", c.getAct()),
                Specs.from("startsAt", from == null ? null : from.atStartOfDay()),
                Specs.to("startsAt", to == null ? null : to.atTime(LocalTime.of(23, 59, 59))),
                Specs.to("price", c.getMaxPrice()));
        return repository.findAll(spec, c.toSort());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void save(PerformanceForm form) {
        Performance performance;
        if (form.getId() == null) {
            performance = new Performance();
        } else {
            performance = findForUpdate(form.getId());
            checkEditable(performance, form.getSeats());
        }
        fill(performance, form);
        repository.save(performance);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void delete(Long id) {
        Performance performance = findForUpdate(id);
        if (bookingRepository.existsByPerformance_IdAndStatusNot(id, BookingStatus.CANCELLED)) {
            throw new OperationException("На представление есть брони. Удалить его можно только после их отмены.");
        }
        bookingRepository.deleteByPerformance_Id(id);
        repository.delete(performance);
    }

    private void fill(Performance performance, PerformanceForm form) {
        Set<Act> acts = new LinkedHashSet<>(actRepository.findAllById(form.getActIds()));
        if (acts.isEmpty()) {
            throw new OperationException("Выбранные номера уже удалены. Обновите страницу и выберите другие.");
        }
        int duration = acts.stream().mapToInt(Act::getDuration).sum();
        checkOverlap(performance.getId(), form.getStartsAt(), form.getStartsAt().plusMinutes(duration));
        performance.setTitle(form.getTitle());
        performance.setStartsAt(form.getStartsAt());
        performance.setPrice(form.getPrice());
        performance.setSeats(form.getSeats());
        performance.setAgeLimit(form.getAgeLimit());
        performance.setActs(acts);
    }

    private void checkEditable(Performance performance, int seats) {
        if (performance.isStarted()) {
            throw new OperationException("Представление уже началось, изменить его нельзя.");
        }
        long booked = bookingRepository.sumSeatsByStatusNot(performance.getId(), BookingStatus.CANCELLED);
        if (seats < booked) {
            throw new OperationException("Уже забронировано мест: " + booked + ". Укажите не меньшее число мест.");
        }
    }

    private void checkOverlap(Long id, LocalDateTime start, LocalDateTime end) {
        for (Performance other : repository.findByStartsAtBetween(start.minusDays(1), end)) {
            if (!other.getId().equals(id) && other.getStartsAt().isBefore(end) && other.getEndsAt().isAfter(start)) {
                throw new OperationException("Арена занята: \"" + other.getTitle() + "\" идёт с "
                        + other.getStartsAt().format(TIME) + " до " + other.getEndsAt().format(TIME) + ".");
            }
        }
    }

    private Performance findForUpdate(Long id) {
        return repository.findForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Представление с ID " + id + " не найдено"));
    }
}
