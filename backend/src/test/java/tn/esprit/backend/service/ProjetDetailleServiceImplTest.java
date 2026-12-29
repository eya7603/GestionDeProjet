package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock ProjetDetailleRepository projetDetailleRepository;
    @Mock ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    @Test
    void addProjetDetaille() {
        ProjetDetaille pd = new ProjetDetaille();
        pd.setTechnologie("Spring Boot");
        pd.setCoutProvisoire(15000.0);
        pd.setDateDebut(LocalDate.of(2026, 1, 15));
        when(projetDetailleRepository.save(pd)).thenReturn(pd);

        ProjetDetaille resultat = service.addProjetDetaille(pd);

        assertEquals("Spring Boot", resultat.getTechnologie());
        assertEquals(15000.0, resultat.getCoutProvisoire());
    }

    @Test
    void getProjetDetaillesByProjet() {
        when(projetDetailleRepository.findByProjetId(2L)).thenReturn(List.of(new ProjetDetaille()));
        assertEquals(1, service.getProjetDetaillesByProjet(2L).size());
    }

    @Test
    void assignProjetDetailleToProjet() {
        ProjetDetaille pd = new ProjetDetaille();
        pd.setId(1L);
        Projet p = new Projet();
        p.setId(4L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetRepository.findById(4L)).thenReturn(Optional.of(p));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(4L, service.assignProjetDetailleToProjet(1L, 4L).getProjet().getId());
    }

    @Test
    void getAllEtDelete() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of());
        assertTrue(service.getAllProjetsDetailles().isEmpty());
        service.deleteProjetDetaille(8L);
        verify(projetDetailleRepository).deleteById(8L);
    }
}
