package ru.circus.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.circus.model.Booking;
import ru.circus.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {

    @Override
    @EntityGraph(attributePaths = {"visitor", "performance"})
    List<Booking> findAll(Specification<Booking> spec, Sort sort);

    @EntityGraph(attributePaths = "performance")
    List<Booking> findByStatusNot(BookingStatus status);

    List<Booking> findByCreatedAtGreaterThanEqual(LocalDateTime time);

    @Query("select coalesce(sum(b.seats), 0) from Booking b"
            + " where b.performance.id = :performanceId and b.status <> :status")
    long sumSeatsByStatusNot(@Param("performanceId") Long performanceId, @Param("status") BookingStatus status);

    boolean existsByVisitor_Id(Long visitorId);

    boolean existsByPerformance_IdAndStatusNot(Long performanceId, BookingStatus status);

    void deleteByPerformance_Id(Long performanceId);
}
