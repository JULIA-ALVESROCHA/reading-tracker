package br.edu.unifal.readingtracker.service;

import static br.edu.unifal.readingtracker.service.DomainRules.add;
import static br.edu.unifal.readingtracker.service.DomainRules.checkLength;
import static br.edu.unifal.readingtracker.service.DomainRules.clean;
import static br.edu.unifal.readingtracker.service.DomainRules.throwIfInvalid;

import br.edu.unifal.readingtracker.dto.FieldErrorDto;
import br.edu.unifal.readingtracker.dto.ThemeDto;
import br.edu.unifal.readingtracker.exception.ConflictException;
import br.edu.unifal.readingtracker.mapper.DtoMapper;
import br.edu.unifal.readingtracker.model.Theme;
import br.edu.unifal.readingtracker.repository.ThemeRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Themes can be listed and created (from the book form). Names are unique, ignoring case. */
@Service
public class ThemeService {

    private final ThemeRepository themeRepository;

    public ThemeService(ThemeRepository themeRepository) {
        this.themeRepository = themeRepository;
    }

    @Transactional(readOnly = true)
    public List<ThemeDto> findAll() {
        return themeRepository.findAll(Sort.by("id")).stream().map(DtoMapper::toDto).toList();
    }

    @Transactional
    public ThemeDto create(ThemeDto dto) {
        String name = clean(dto.name());
        List<FieldErrorDto> errors = new ArrayList<>();
        if (name == null) {
            add(errors, "name", "Theme name is required");
        } else {
            checkLength(errors, "name", name, DomainRules.MAX_TEXT);
        }
        throwIfInvalid(errors);
        if (themeRepository.findFirstByNameIgnoreCase(name).isPresent()) {
            throw new ConflictException("A theme with this name already exists");
        }
        return DtoMapper.toDto(themeRepository.save(new Theme(name)));
    }
}
