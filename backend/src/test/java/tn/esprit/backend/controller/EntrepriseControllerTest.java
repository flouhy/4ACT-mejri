package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.EntrepriseRequest;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseControllerTest {

    @Mock
    IEntrepriseService service;

    @InjectMocks
    EntrepriseController controller;

    @Test
    void add_ignoreLIdEnvoyeParLeClient() {
        when(service.addEntreprise(any())).thenAnswer(i -> i.getArgument(0));
        Entreprise result = controller.addEntreprise(new EntrepriseRequest(99L, "Esprit", "Ariana"));
        assertThat(result.getId()).isNull();
        assertThat(result.getNom()).isEqualTo("Esprit");
        assertThat(result.getAdresse()).isEqualTo("Ariana");
    }

    @Test
    void update_conserveLId() {
        when(service.updateEntreprise(any())).thenAnswer(i -> i.getArgument(0));
        Entreprise result = controller.updateEntreprise(new EntrepriseRequest(5L, "Esprit", "Tunis"));
        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getAdresse()).isEqualTo("Tunis");
    }

    @Test
    void delete_appelleLeService() {
        controller.deleteEntreprise(3L);
        verify(service).deleteEntreprise(3L);
    }

    @Test
    void get_et_all_renvoientCeQueDonneLeService() {
        Entreprise e = Entreprise.builder().id(1L).nom("A").build();
        when(service.getEntrepriseById(1L)).thenReturn(e);
        when(service.getAllEntreprises()).thenReturn(List.of(e));
        assertThat(controller.getEntrepriseById(1L)).isSameAs(e);
        assertThat(controller.getAllEntreprises()).containsExactly(e);
    }
}
