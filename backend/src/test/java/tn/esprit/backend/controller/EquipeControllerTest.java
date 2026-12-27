package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.EquipeRequest;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    @Mock
    IEquipeService service;

    @InjectMocks
    EquipeController controller;

    @Test
    void add_ignoreLId_etNeGardeQueLIdDeLEntreprise() {
        when(service.addEquipe(any())).thenAnswer(i -> i.getArgument(0));
        EquipeRequest req = new EquipeRequest(99L, "Alpha", "Backend", new EquipeRequest.EntrepriseRef(2L));
        Equipe result = controller.addEquipe(req);
        assertThat(result.getId()).isNull();
        assertThat(result.getNom()).isEqualTo("Alpha");
        assertThat(result.getSpecialite()).isEqualTo("Backend");
        assertThat(result.getEntreprise().getId()).isEqualTo(2L);
        assertThat(result.getEntreprise().getNom()).isNull();
    }

    @Test
    void add_sansEntreprise() {
        when(service.addEquipe(any())).thenAnswer(i -> i.getArgument(0));
        Equipe result = controller.addEquipe(new EquipeRequest(null, "Beta", "Front", null));
        assertThat(result.getEntreprise()).isNull();
    }

    @Test
    void add_entrepriseSansId() {
        when(service.addEquipe(any())).thenAnswer(i -> i.getArgument(0));
        Equipe result = controller.addEquipe(new EquipeRequest(null, "Gamma", "QA", new EquipeRequest.EntrepriseRef(null)));
        assertThat(result.getEntreprise()).isNull();
    }

    @Test
    void update_conserveLId() {
        when(service.updateEquipe(any())).thenAnswer(i -> i.getArgument(0));
        Equipe result = controller.updateEquipe(new EquipeRequest(7L, "Alpha", "DevOps", null));
        assertThat(result.getId()).isEqualTo(7L);
    }

    @Test
    void delete_appelleLeService() {
        controller.deleteEquipe(4L);
        verify(service).deleteEquipe(4L);
    }

    @Test
    void lectures_et_affectations() {
        Equipe e = Equipe.builder().id(1L).nom("A").build();
        when(service.getEquipeById(1L)).thenReturn(e);
        when(service.getAllEquipes()).thenReturn(List.of(e));
        when(service.getEquipesByEntreprise(2L)).thenReturn(List.of(e));
        when(service.assignEquipeToEntreprise(1L, 2L)).thenReturn(e);
        when(service.assignEquipeToProjet(1L, 3L)).thenReturn(e);
        assertThat(controller.getEquipeById(1L)).isSameAs(e);
        assertThat(controller.getAllEquipes()).containsExactly(e);
        assertThat(controller.getEquipesByEntreprise(2L)).containsExactly(e);
        assertThat(controller.assignEquipeToEntreprise(1L, 2L)).isSameAs(e);
        assertThat(controller.assignEquipeToProjet(1L, 3L)).isSameAs(e);
    }
}
