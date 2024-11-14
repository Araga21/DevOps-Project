package tn.esprit.spring.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.esprit.spring.entities.Piste;
import tn.esprit.spring.entities.Skier;
import tn.esprit.spring.entities.Subscription;
import tn.esprit.spring.entities.TypeSubscription;
import tn.esprit.spring.repositories.IPisteRepository;
import tn.esprit.spring.repositories.ISkierRepository;
import tn.esprit.spring.repositories.ISubscriptionRepository;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SkierServicesImplTest {

    @Mock
    private ISkierRepository skierRepository;

    @Mock
    private ISubscriptionRepository subscriptionRepository;

    @Mock
    private IPisteRepository pisteRepository;

    @InjectMocks
    private SkierServicesImpl skierServices;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAddSkierWithAnnualSubscriptionEndDate() {
        Skier skier = new Skier();
        Subscription subscription = new Subscription();
        subscription.setTypeSub(TypeSubscription.ANNUAL);
        subscription.setStartDate(LocalDate.of(2024, 1, 1));
        skier.setSubscription(subscription);

        when(skierRepository.save(skier)).thenReturn(skier);

        Skier result = skierServices.addSkier(skier);

        assertNotNull(result);
        assertEquals(LocalDate.of(2025, 1, 1), result.getSubscription().getEndDate());
        verify(skierRepository, times(1)).save(skier);
    }

    @Test
    void testAssignSkierToPiste() {
        Long skierId = 1L;
        Long pisteId = 1L;
        Skier skier = new Skier();
        skier.setNumSkier(skierId);
        skier.setPistes(new HashSet<>());

        Piste piste = new Piste();
        piste.setNumPiste(pisteId);

        when(skierRepository.findById(skierId)).thenReturn(Optional.of(skier));
        when(pisteRepository.findById(pisteId)).thenReturn(Optional.of(piste));
        when(skierRepository.save(skier)).thenReturn(skier);

        Skier result = skierServices.assignSkierToPiste(skierId, pisteId);

        assertNotNull(result);
        assertTrue(result.getPistes().contains(piste));
        verify(skierRepository, times(1)).save(skier);
    }

    @Test
    void testRemoveSkier() {
        Long skierId = 1L;
        doNothing().when(skierRepository).deleteById(skierId);

        skierServices.removeSkier(skierId);

        verify(skierRepository, times(1)).deleteById(skierId);
    }

    @Test
    void testRetrieveSkier() {
        Long skierId = 1L;
        Skier skier = new Skier();
        skier.setNumSkier(skierId);

        when(skierRepository.findById(skierId)).thenReturn(Optional.of(skier));

        Skier result = skierServices.retrieveSkier(skierId);

        assertNotNull(result);
        assertEquals(skierId, result.getNumSkier());
        verify(skierRepository, times(1)).findById(skierId);
    }

    @Test
    void testRetrieveSkierNotFound() {
        Long skierId = 1L;
        when(skierRepository.findById(skierId)).thenReturn(Optional.empty());

        Skier result = skierServices.retrieveSkier(skierId);

        assertNull(result);
        verify(skierRepository, times(1)).findById(skierId);
    }



    @Test
    void testRetrieveAllSkiersEmpty() {
        when(skierRepository.findAll()).thenReturn(Collections.emptyList());

        List<Skier> result = skierServices.retrieveAllSkiers();

        assertTrue(result.isEmpty());
        verify(skierRepository, times(1)).findAll();
    }


}
