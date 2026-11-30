package br.edu.unifal.readingtracker.repository;

import br.edu.unifal.readingtracker.model.Country;
import org.springframework.data.jpa.repository.JpaRepository;

/** Data access for countries. Spring Data generates the implementation. */
public interface CountryRepository extends JpaRepository<Country, Long> {
}
