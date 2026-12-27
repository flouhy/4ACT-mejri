package tn.esprit.backend.dto;

import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

public record ProjetDetailleRequest(Long id, String description, String technologie,
                                    Double coutProvisoire, LocalDate dateDebut) {

    public ProjetDetaille toEntity(Long forcedId) {
        return ProjetDetaille.builder()
                .id(forcedId)
                .description(description)
                .technologie(technologie)
                .coutProvisoire(coutProvisoire)
                .dateDebut(dateDebut)
                .build();
    }
}
