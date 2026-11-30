package ru.circus.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.circus.model.Performance;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PerformanceRepository extends JpaRepository<Performance, Long>, JpaSpecificationExecutor<Performance> {

    @Override
    @EntityGraph(attributePaths = "acts")
    List<Performance> findAll(Specification<Performance> spec, Sort sort);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Performance p where p.id = :id")
    Optional<Performance> findForUpdate(@Param("id") Long id);

    List<Performance> findByStartsAtBetween(LocalDateTime from, LocalDateTime to);

    List<Performance> findByStartsAtAfterOrderByStartsAt(LocalDateTime time);

    boolean existsByActs_Id(Long actId);
}
