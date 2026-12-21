package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private String description;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProjetMembre> membres = new ArrayList<>();

    @OneToOne(
            mappedBy = "projet",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private ProductBacklog productBacklog;

    public void attachProductBacklog(ProductBacklog backlog) {
        if (this.productBacklog != null && this.productBacklog != backlog) {
            this.productBacklog.setProjet(null);
        }
        this.productBacklog = backlog;
        if (backlog != null && backlog.getProjet() != this) {
            backlog.setProjet(this);
        }
    }

    public void detachProductBacklog() {
        if (this.productBacklog != null) {
            this.productBacklog.setProjet(null);
            this.productBacklog = null;
        }
    }

    public void addMembre(ProjetMembre membre) {
        if (membre != null && !this.membres.contains(membre)) {
            this.membres.add(membre);
            membre.setProjet(this);
        }
    }

    public void removeMembre(ProjetMembre membre) {
        if (membre != null && this.membres.remove(membre)) {
            membre.setProjet(null);
        }
    }
}