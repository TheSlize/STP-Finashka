package ru.circus.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.circus.model.Act;

import java.util.List;

public interface ActRepository extends JpaRepository<Act, Long>, JpaSpecificationExecutor<Act> {

    @Override
    @EntityGraph(attributePaths = "artists")
    List<Act> findAll(Specification<Act> spec, Sort sort);

    boolean existsByArtists_Id(Long artistId);
}
