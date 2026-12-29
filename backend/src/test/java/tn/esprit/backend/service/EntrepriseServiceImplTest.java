package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    @Test
    void addEntreprise() {
        Entreprise e = new Entreprise();
        e.setNom("ESPRIT");
        e.setAdresse("Ariana");
        when(entrepriseRepository.save(e)).thenReturn(e);

        Entreprise resultat = entrepriseService.addEntreprise(e);

        assertEquals("ESPRIT", resultat.getNom());
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise() {
        Entreprise e = new Entreprise();
        e.setId(1L);
        e.setAdresse("Tunis");
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertEquals("Tunis", entrepriseService.updateEntreprise(e).getAdresse());
    }

    @Test
    void getEntrepriseById() {
        Entreprise e = new Entreprise();
        e.setId(3L);
        when(entrepriseRepository.findById(3L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findById(4L)).thenReturn(Optional.empty());

        assertEquals(3L, entrepriseService.getEntrepriseById(3L).getId());
        assertNull(entrepriseService.getEntrepriseById(4L));
    }

    @Test
    void getAllEntreprises() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(new Entreprise()));
        assertEquals(1, entrepriseService.getAllEntreprises().size());
    }

    @Test
    void deleteEntreprise() {
        entrepriseService.deleteEntreprise(2L);
        verify(entrepriseRepository).deleteById(2L);
    }
}
