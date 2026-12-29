package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests unitaires (JUnit 5 + Mockito) : le repository est simulé, aucune base n'est utilisée. */
@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    @Test
    void addProjet_doitSauvegarderEtRetournerLeProjet() {
        Projet p = new Projet();
        p.setSujet("Migration Cloud");
        when(projetRepository.save(p)).thenReturn(p);

        Projet resultat = projetService.addProjet(p);

        assertEquals("Migration Cloud", resultat.getSujet());
        verify(projetRepository, times(1)).save(p);
    }

    @Test
    void updateProjet_doitAppelerSave() {
        Projet p = new Projet();
        p.setId(1L);
        p.setSujet("Nouveau sujet");
        when(projetRepository.save(p)).thenReturn(p);

        assertEquals("Nouveau sujet", projetService.updateProjet(p).getSujet());
        verify(projetRepository).save(p);
    }

    @Test
    void getProjetById_existant() {
        Projet p = new Projet();
        p.setId(1L);
        when(projetRepository.findById(1L)).thenReturn(Optional.of(p));

        assertNotNull(projetService.getProjetById(1L));
    }

    @Test
    void getProjetById_inexistant_retourneNull() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(projetService.getProjetById(99L));
    }

    @Test
    void getAllProjets_retourneLaListe() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet(), new Projet()));

        assertEquals(2, projetService.getAllProjets().size());
    }

    @Test
    void deleteProjet_appelleDeleteById() {
        projetService.deleteProjet(5L);
        verify(projetRepository).deleteById(5L);
    }
}
