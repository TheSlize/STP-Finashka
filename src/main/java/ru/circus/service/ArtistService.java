package ru.circus.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.circus.model.Artist;
import ru.circus.repository.ActRepository;
import ru.circus.repository.ArtistRepository;

import java.util.List;

@Service
public class ArtistService {

    private final ArtistRepository repository;
    private final ActRepository actRepository;

    public ArtistService(ArtistRepository repository, ActRepository actRepository) {
        this.repository = repository;
        this.actRepository = actRepository;
    }

    @Transactional(readOnly = true)
    public List<Artist> search(ArtistCriteria c) {
        Specification<Artist> spec = Specification.allOf(
                Specs.contains("fullName", c.getFullName()),
                Specs.contains("genre", c.getGenre()),
                Specs.from("hireDate", c.getHiredFrom()),
                Specs.to("hireDate", c.getHiredTo()));
        return repository.findAll(spec, c.toSort());
    }

    @Transactional(readOnly = true)
    public List<Artist> findAll() {
        return repository.findAll(Sort.by("fullName"));
    }

    @Transactional
    public void save(Artist artist) {
        if (artist.getId() != null) {
            find(artist.getId());
        }
        repository.save(artist);
    }

    @Transactional
    public void delete(Long id) {
        Artist artist = find(id);
        if (actRepository.existsByArtists_Id(id)) {
            throw new OperationException("Артист участвует в номерах. Сначала уберите его из состава номеров.");
        }
        repository.delete(artist);
    }

    private Artist find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Артист с ID " + id + " не найден"));
    }
}
