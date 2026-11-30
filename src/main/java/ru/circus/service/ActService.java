package ru.circus.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.circus.dto.ActForm;
import ru.circus.model.Act;
import ru.circus.model.Artist;
import ru.circus.repository.ActRepository;
import ru.circus.repository.ArtistRepository;
import ru.circus.repository.PerformanceRepository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class ActService {

    private final ActRepository repository;
    private final ArtistRepository artistRepository;
    private final PerformanceRepository performanceRepository;

    public ActService(ActRepository repository, ArtistRepository artistRepository,
                      PerformanceRepository performanceRepository) {
        this.repository = repository;
        this.artistRepository = artistRepository;
        this.performanceRepository = performanceRepository;
    }

    @Transactional(readOnly = true)
    public List<Act> search(ActCriteria c) {
        Specification<Act> spec = Specification.allOf(
                Specs.contains("title", c.getTitle()),
                Specs.contains("genre", c.getGenre()),
                Specs.itemContains(Act.class, "artists", "fullName", c.getArtist()),
                Specs.to("duration", c.getMaxDuration()));
        return repository.findAll(spec, c.toSort());
    }

    @Transactional(readOnly = true)
    public List<Act> findAll() {
        return repository.findAll(Sort.by("title"));
    }

    @Transactional
    public void save(ActForm form) {
        Act act = form.getId() == null ? new Act() : find(form.getId());
        fill(act, form);
        repository.save(act);
    }

    @Transactional
    public void delete(Long id) {
        Act act = find(id);
        if (performanceRepository.existsByActs_Id(id)) {
            throw new OperationException("Номер входит в программу представлений. Сначала уберите его из программы.");
        }
        repository.delete(act);
    }

    private void fill(Act act, ActForm form) {
        Set<Artist> artists = new LinkedHashSet<>(artistRepository.findAllById(form.getArtistIds()));
        if (artists.isEmpty()) {
            throw new OperationException("Выбранные артисты уже удалены. Обновите страницу и выберите других.");
        }
        act.setTitle(form.getTitle());
        act.setGenre(form.getGenre());
        act.setDuration(form.getDuration());
        act.setDescription(form.getDescription());
        act.setArtists(artists);
    }

    private Act find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Номер с ID " + id + " не найден"));
    }
}
