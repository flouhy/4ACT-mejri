package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.ProjetDetailleRequest;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleControllerTest {

    @Mock
    IProjetDetailleService service;

    @InjectMocks
    ProjetDetailleController controller;

    @Test
    void add_ignoreLId_etCopieTousLesChamps() {
        when(service.addProjetDetaille(any())).thenAnswer(i -> i.getArgument(0));
        LocalDate debut = LocalDate.of(2027, 1, 15);
        ProjetDetaille result = controller.addProjetDetaille(
                new ProjetDetailleRequest(99L, "API REST", "Spring Boot", 1500.0, debut));
        assertThat(result.getId()).isNull();
        assertThat(result.getDescription()).isEqualTo("API REST");
        assertThat(result.getTechnologie()).isEqualTo("Spring Boot");
        assertThat(result.getCoutProvisoire()).isEqualTo(1500.0);
        assertThat(result.getDateDebut()).isEqualTo(debut);
    }

    @Test
    void update_conserveLId() {
        when(service.updateProjetDetaille(any())).thenAnswer(i -> i.getArgument(0));
        ProjetDetaille result = controller.updateProjetDetaille(
                new ProjetDetailleRequest(6L, "D", "Angular", 900.0, null));
        assertThat(result.getId()).isEqualTo(6L);
    }

    @Test
    void delete_appelleLeService() {
        controller.deleteProjetDetaille(5L);
        verify(service).deleteProjetDetaille(5L);
    }

    @Test
    void lectures_et_affectation() {
        ProjetDetaille d = ProjetDetaille.builder().id(1L).description("X").build();
        when(service.getProjetDetailleById(1L)).thenReturn(d);
        when(service.getAllProjetsDetailles()).thenReturn(List.of(d));
        when(service.getProjetDetaillesByProjet(2L)).thenReturn(List.of(d));
        when(service.assignProjetDetailleToProjet(1L, 2L)).thenReturn(d);
        assertThat(controller.getProjetDetailleById(1L)).isSameAs(d);
        assertThat(controller.getAllProjetsDetailles()).containsExactly(d);
        assertThat(controller.getProjetDetaillesByProjet(2L)).containsExactly(d);
        assertThat(controller.assignProjetDetailleToProjet(1L, 2L)).isSameAs(d);
    }
}
