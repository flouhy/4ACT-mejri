package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.ProjetRequest;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetControllerTest {

    @Mock
    IProjetService service;

    @InjectMocks
    ProjetController controller;

    @Test
    void add_ignoreLId() {
        when(service.addProjet(any())).thenAnswer(i -> i.getArgument(0));
        Projet result = controller.addProjet(new ProjetRequest(99L, "Gestion de stock"));
        assertThat(result.getId()).isNull();
        assertThat(result.getSujet()).isEqualTo("Gestion de stock");
    }

    @Test
    void update_conserveLId() {
        when(service.updateProjet(any())).thenAnswer(i -> i.getArgument(0));
        Projet result = controller.updateProjet(new ProjetRequest(8L, "Nouveau sujet"));
        assertThat(result.getId()).isEqualTo(8L);
    }

    @Test
    void delete_appelleLeService() {
        controller.deleteProjet(2L);
        verify(service).deleteProjet(2L);
    }

    @Test
    void get_et_all() {
        Projet p = Projet.builder().id(1L).sujet("S").build();
        when(service.getProjetById(1L)).thenReturn(p);
        when(service.getAllProjets()).thenReturn(List.of(p));
        assertThat(controller.getProjetById(1L)).isSameAs(p);
        assertThat(controller.getAllProjets()).containsExactly(p);
    }
}
