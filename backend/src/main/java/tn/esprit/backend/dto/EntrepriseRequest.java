package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;

public record EntrepriseRequest(Long id, String nom, String adresse) {

    public Entreprise toEntity(Long forcedId) {
        return Entreprise.builder()
                .id(forcedId)
                .nom(nom)
                .adresse(adresse)
                .build();
    }
}
