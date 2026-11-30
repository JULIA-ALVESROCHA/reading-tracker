package br.edu.unifal.readingtracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A country from the fixed list in the seed. Never created or changed through the API. */
@Entity
@Table(name = "countries")
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    protected Country() {
        // required by JPA
    }

    public Country(String name) {
        this.name = name;
    }

    public Long getId() { return id; }

    public String getName() { return name; }
}
