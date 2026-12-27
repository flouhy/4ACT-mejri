package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;

public record ProjetRequest(Long id, String sujet) {

    public Projet toEntity(Long forcedId) {
        return Projet.builder()
                .id(forcedId)
                .sujet(sujet)
                .build();
    }
}
