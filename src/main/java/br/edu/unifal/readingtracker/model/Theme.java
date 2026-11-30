package br.edu.unifal.readingtracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A theme tag for books. Names are unique, ignoring upper/lower case (checked in ThemeService). */
@Entity
@Table(name = "themes")
public class Theme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    protected Theme() {
        // required by JPA
    }

    public Theme(String name) {
        this.name = name;
    }

    public Long getId() { return id; }

    public String getName() { return name; }
}
