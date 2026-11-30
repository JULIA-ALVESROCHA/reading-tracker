package br.edu.unifal.readingtracker.repository;

import br.edu.unifal.readingtracker.model.Theme;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Data access for themes. */
public interface ThemeRepository extends JpaRepository<Theme, Long> {

    /** Used to keep theme names unique, ignoring upper/lower case. */
    Optional<Theme> findFirstByNameIgnoreCase(String name);
}
