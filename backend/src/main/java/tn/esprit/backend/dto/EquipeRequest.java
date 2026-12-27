package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

public record EquipeRequest(Long id, String nom, String specialite, EntrepriseRef entreprise) {

    public record EntrepriseRef(Long id) {}

    public Equipe toEntity(Long forcedId) {
        Entreprise ref = (entreprise != null && entreprise.id() != null)
                ? Entreprise.builder().id(entreprise.id()).build()
                : null;
        return Equipe.builder()
                .id(forcedId)
                .nom(nom)
                .specialite(specialite)
                .entreprise(ref)
                .build();
    }
}
