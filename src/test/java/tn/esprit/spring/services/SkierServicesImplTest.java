package tn.esprit.spring.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import tn.esprit.spring.entities.*;
import tn.esprit.spring.repositories.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test") // Activates the test profile
class SkierServicesImplTest {

    @Mock
    private ISkierRepository skierRepository;

    @Mock
    private ISubscriptionRepository subscriptionRepository;

    @Mock
    private ICourseRepository courseRepository;

    @Mock
    private IRegistrationRepository registrationRepository;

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
}
