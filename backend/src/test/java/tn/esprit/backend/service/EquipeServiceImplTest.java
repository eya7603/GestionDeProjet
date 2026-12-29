package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock EquipeRepository equipeRepository;
    @Mock EntrepriseRepository entrepriseRepository;
    @Mock ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    @Test
    void addEquipe() {
        Equipe eq = new Equipe();
        eq.setNom("DevOps Team");
        when(equipeRepository.save(eq)).thenReturn(eq);

        assertEquals("DevOps Team", equipeService.addEquipe(eq).getNom());
    }

    @Test
    void getEquipesByEntreprise() {
        when(equipeRepository.findByEntrepriseId(1L)).thenReturn(List.of(new Equipe(), new Equipe()));
        assertEquals(2, equipeService.getEquipesByEntreprise(1L).size());
    }

    @Test
    void assignEquipeToEntreprise() {
        Equipe eq = new Equipe();
        eq.setId(1L);
        Entreprise ent = new Entreprise();
        ent.setId(7L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(entrepriseRepository.findById(7L)).thenReturn(Optional.of(ent));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe resultat = equipeService.assignEquipeToEntreprise(1L, 7L);

        assertEquals(7L, resultat.getEntreprise().getId());
    }

    @Test
    void assignEquipeToProjet() {
        Equipe eq = new Equipe();          // le constructeur vide initialise la liste des projets
        eq.setId(1L);
        Projet p = new Projet();
        p.setId(3L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(p));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe resultat = equipeService.assignEquipeToProjet(1L, 3L);

        assertEquals(1, resultat.getProjets().size());
        assertEquals(3L, resultat.getProjets().get(0).getId());
    }

    @Test
    void deleteEquipe() {
        equipeService.deleteEquipe(9L);
        verify(equipeRepository).deleteById(9L);
    }
}
