package br.edu.unifal.readingtracker.service;

import br.edu.unifal.readingtracker.dto.CountryDto;
import br.edu.unifal.readingtracker.mapper.DtoMapper;
import br.edu.unifal.readingtracker.repository.CountryRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Countries are a fixed list from the seed: this service only reads them. */
@Service
public class CountryService {

    private final CountryRepository countryRepository;

    public CountryService(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Transactional(readOnly = true)
    public List<CountryDto> findAll() {
        return countryRepository.findAll(Sort.by("name")).stream().map(DtoMapper::toDto).toList();
    }
}
