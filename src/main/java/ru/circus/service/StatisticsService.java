package ru.circus.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.circus.dto.Bar;
import ru.circus.dto.Statistics;
import ru.circus.model.Booking;
import ru.circus.model.BookingStatus;
import ru.circus.model.Role;
import ru.circus.repository.ActRepository;
import ru.circus.repository.ArtistRepository;
import ru.circus.repository.BookingRepository;
import ru.circus.repository.PerformanceRepository;
import ru.circus.repository.UserRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private static final int DAYS = 14;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM");
    private static final DateTimeFormatter DAY_TIME = DateTimeFormatter.ofPattern("dd.MM HH:mm");

    private final UserRepository userRepository;
    private final ArtistRepository artistRepository;
    private final ActRepository actRepository;
    private final PerformanceRepository performanceRepository;
    private final BookingRepository bookingRepository;

    public StatisticsService(UserRepository userRepository, ArtistRepository artistRepository,
                             ActRepository actRepository, PerformanceRepository performanceRepository,
                             BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.artistRepository = artistRepository;
        this.actRepository = actRepository;
        this.performanceRepository = performanceRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public Statistics collect() {
        List<Booking> bookings = bookingRepository.findByStatusNot(BookingStatus.CANCELLED);
        List<Booking> paid = bookings.stream().filter(b -> b.getStatus() == BookingStatus.PAID).toList();
        return new Statistics(
                userRepository.count(),
                artistRepository.count(),
                actRepository.count(),
                performanceRepository.count(),
                averageWait(paid, Booking::getPaidAt),
                averageWait(bookings, b -> b.getPerformance().getStartsAt()),
                usersByRole(),
                bookingsByDay(),
                occupancy());
    }

    private List<Bar> usersByRole() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Role role : Role.values()) {
            counts.put(role.getLabel(), userRepository.countByRole(role));
        }
        return toBars(counts);
    }

    private List<Bar> bookingsByDay() {
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(DAYS - 1);
        Map<LocalDate, Long> byDate = bookingRepository.findByCreatedAtGreaterThanEqual(from.atStartOfDay()).stream()
                .collect(Collectors.groupingBy(b -> b.getCreatedAt().toLocalDate(), Collectors.counting()));
        Map<String, Long> counts = new LinkedHashMap<>();
        for (LocalDate day = from; !day.isAfter(today); day = day.plusDays(1)) {
            counts.put(day.format(DAY), byDate.getOrDefault(day, 0L));
        }
        return toBars(counts);
    }

    private List<Bar> occupancy() {
        return performanceRepository.findByStartsAtAfterOrderByStartsAt(LocalDateTime.now()).stream()
                .map(p -> {
                    int booked = p.getSeats() - p.getFreeSeats();
                    String label = p.getTitle() + ", " + p.getStartsAt().format(DAY_TIME);
                    return new Bar(label, booked, booked * 100 / p.getSeats());
                })
                .toList();
    }

    private static List<Bar> toBars(Map<String, Long> counts) {
        long max = counts.values().stream().mapToLong(Long::longValue).max().orElse(0);
        List<Bar> bars = new ArrayList<>();
        counts.forEach((label, count) ->
                bars.add(new Bar(label, count, max == 0 ? 0 : (int) (count * 100 / max))));
        return bars;
    }

    private static String averageWait(List<Booking> bookings, Function<Booking, LocalDateTime> end) {
        if (bookings.isEmpty()) {
            return "нет данных";
        }
        long minutes = bookings.stream()
                .mapToLong(b -> Duration.between(b.getCreatedAt(), end.apply(b)).toMinutes())
                .sum() / bookings.size();
        long days = minutes / (24 * 60);
        long hours = minutes / 60 % 24;
        return (days > 0 ? days + " д " : "") + (days > 0 || hours > 0 ? hours + " ч " : "") + minutes % 60 + " мин";
    }
}
