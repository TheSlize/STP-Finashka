package ru.circus.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.circus.model.Act;
import ru.circus.model.AppUser;
import ru.circus.model.Artist;
import ru.circus.model.Booking;
import ru.circus.model.Performance;
import ru.circus.model.Role;
import ru.circus.repository.ActRepository;
import ru.circus.repository.ArtistRepository;
import ru.circus.repository.BookingRepository;
import ru.circus.repository.PerformanceRepository;
import ru.circus.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ArtistRepository artistRepository;
    private final ActRepository actRepository;
    private final PerformanceRepository performanceRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, ArtistRepository artistRepository,
                           ActRepository actRepository, PerformanceRepository performanceRepository,
                           BookingRepository bookingRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.artistRepository = artistRepository;
        this.actRepository = actRepository;
        this.performanceRepository = performanceRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        user("admin", Role.ADMIN, "Орлова Марина Сергеевна", LocalDate.of(1984, 3, 12), "+7 900 100-00-01");
        user("manager", Role.MANAGER, "Белов Антон Игоревич", LocalDate.of(1990, 7, 25), "+7 900 100-00-02");
        user("cashier", Role.CASHIER, "Громова Елена Павловна", LocalDate.of(1995, 11, 3), "+7 900 100-00-03");
        AppUser visitor = user("visitor", Role.VISITOR, "Иванов Иван Иванович", LocalDate.of(1998, 5, 17), "+7 900 200-00-01");
        AppUser petrova = user("petrova", Role.VISITOR, "Петрова Анна Дмитриевна", LocalDate.of(1987, 1, 30), "+7 900 200-00-02");
        AppUser sidorov = user("sidorov", Role.VISITOR, "Сидоров Пётр Алексеевич", LocalDate.of(2001, 9, 8), "+7 900 200-00-03");

        Artist kuznetsov = artist("Кузнецов Олег Викторович", "Клоунада", LocalDate.of(1979, 4, 1), 2005, "Ковёрный клоун, автор реприз");
        Artist sokolova = artist("Соколова Дарья Андреевна", "Воздушная гимнастика", LocalDate.of(1996, 8, 14), 2017, "Работает на полотнах и кольце");
        Artist volkov = artist("Волков Роман Юрьевич", "Воздушная гимнастика", LocalDate.of(1993, 2, 20), 2015, "Ловитор воздушного полёта");
        Artist morozov = artist("Морозов Илья Павлович", "Жонглирование", LocalDate.of(1999, 12, 5), 2020, "Жонглирует семью булавами");
        Artist lebedeva = artist("Лебедева Ольга Николаевна", "Дрессура", LocalDate.of(1985, 6, 9), 2010, "Дрессировщица собак");
        Artist fedorov = artist("Фёдоров Максим Олегович", "Иллюзия", LocalDate.of(1988, 10, 31), 2013, "Иллюзионист и манипулятор");
        Artist novikova = artist("Новикова Алина Романовна", "Акробатика", LocalDate.of(2000, 3, 27), 2021, "Акробатка на подкидной доске");
        Artist popov = artist("Попов Дмитрий Андреевич", "Акробатика", LocalDate.of(1997, 7, 19), 2018, "Силовой акробат");

        Act clowns = act("Весёлая реприза", "Клоунада", 15, "Клоунский номер с участием зрителей", Set.of(kuznetsov));
        Act flight = act("Полёт под куполом", "Воздушная гимнастика", 20, "Воздушный полёт без страховочной сетки", Set.of(sokolova, volkov));
        Act juggling = act("Огненные булавы", "Жонглирование", 12, "Жонглирование горящими булавами", Set.of(morozov));
        Act dogs = act("Хвостатая команда", "Дрессура", 18, "Футбол с дрессированными собаками", Set.of(lebedeva, kuznetsov));
        Act magic = act("Исчезновение", "Иллюзия", 25, "Классическая иллюзия с исчезновением ассистента", Set.of(fedorov, sokolova));
        Act board = act("Подкидная доска", "Акробатика", 16, "Прыжки с подкидной доски в колонну", Set.of(novikova, popov));

        LocalDate today = LocalDate.now();
        Performance autumn = performance("Осенний парад", today.minusDays(6), 18, 900, 120, 0, Set.of(clowns, juggling, board));
        Performance family = performance("Семейный выходной", today.plusDays(2), 12, 800, 60, 0, Set.of(clowns, dogs, juggling));
        Performance dome = performance("Под куполом", today.plusDays(4), 19, 1500, 100, 6, Set.of(flight, board, clowns));
        Performance night = performance("Ночь иллюзий", today.plusDays(7), 20, 2000, 80, 12, Set.of(magic, juggling, flight));
        Performance gala = performance("Новогоднее гала", today.plusDays(14), 18, 2500, 150, 6, Set.of(clowns, flight, dogs, magic, board));

        booking(visitor, autumn, 2, 12, 3);
        booking(petrova, autumn, 4, 10, 26);
        booking(sidorov, autumn, 1, 9, 5);
        booking(petrova, family, 3, 5, 8);
        booking(visitor, dome, 2, 4, 2);
        booking(sidorov, night, 2, 3, 14);
        booking(petrova, gala, 5, 2, 1);
        booking(visitor, family, 4, 1, null);
        booking(sidorov, gala, 2, 1, null);
        booking(visitor, night, 1, 8, null).cancel();
    }

    private AppUser user(String username, Role role, String fullName, LocalDate birthDate, String phone) {
        AppUser user = new AppUser(username, passwordEncoder.encode(username), role);
        user.setFullName(fullName);
        user.setBirthDate(birthDate);
        user.setPhone(phone);
        user.setEmail(username + "@example.com");
        return userRepository.save(user);
    }

    private Artist artist(String fullName, String genre, LocalDate birthDate, int hireYear, String description) {
        return artistRepository.save(new Artist(fullName, genre, birthDate, LocalDate.of(hireYear, 9, 1), description));
    }

    private Act act(String title, String genre, int duration, String description, Set<Artist> artists) {
        return actRepository.save(new Act(title, genre, duration, description, artists));
    }

    private Performance performance(String title, LocalDate date, int hour, int price, int seats, int ageLimit,
                                    Set<Act> acts) {
        return performanceRepository.save(new Performance(title, date.atTime(hour, 0), BigDecimal.valueOf(price),
                seats, ageLimit, acts));
    }

    private Booking booking(AppUser visitor, Performance performance, int seats, int daysAgo, Integer hoursToPay) {
        LocalDateTime createdAt = LocalDateTime.now().minusDays(daysAgo);
        Booking booking = new Booking(visitor, performance, seats, createdAt);
        if (hoursToPay != null) {
            booking.pay(createdAt.plusHours(hoursToPay));
        }
        return bookingRepository.save(booking);
    }
}
