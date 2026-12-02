package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import tn.esprit.autoloc.AutolocApiApplication;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.PaiementMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchedulerServicesUnitTests {

    @Mock
    private IContratRepository contratRepository;

    @Mock
    private IReservationRepository reservationRepository;

    @Mock
    private IVehiculeRepository vehiculeRepository;

    private ContratSchedulerService contratSchedulerService;
    private VehiculeSchedulerService vehiculeSchedulerService;

    @BeforeEach
    void setUp() {
        ContratMapper contratMapper = new ContratMapper(new PaiementMapper());
        contratSchedulerService = new ContratSchedulerService(contratRepository, contratMapper);
        vehiculeSchedulerService = new VehiculeSchedulerService(reservationRepository, vehiculeRepository);
    }

    @Test
    @DisplayName("@EnableScheduling et expressions cron configurées correctement")
    void verifierConfigurationSchedulingEtCron() throws NoSuchMethodException {
        assertThat(AutolocApiApplication.class.isAnnotationPresent(EnableScheduling.class)).isTrue();

        Method contratMethod = ContratSchedulerService.class.getMethod("verifierContratsArrivantAEcheance");
        Scheduled contratScheduled = contratMethod.getAnnotation(Scheduled.class);
        assertThat(contratScheduled).isNotNull();
        assertThat(contratScheduled.cron()).isEqualTo("0 0 7 * * MON-FRI");

        CronExpression contratCron = CronExpression.parse(contratScheduled.cron());
        // Vendredi 2026-12-04 06:00 -> prochain déclenchement vendredi 07:00, puis lundi 07:00
        LocalDateTime vendrediMatin = contratCron.next(LocalDateTime.of(2026, 12, 4, 6, 0));
        assertThat(vendrediMatin).isEqualTo(LocalDateTime.of(2026, 12, 4, 7, 0));
        LocalDateTime lundiMatin = contratCron.next(vendrediMatin);
        assertThat(lundiMatin.getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
        assertThat(lundiMatin).isEqualTo(LocalDateTime.of(2026, 12, 7, 7, 0));

        Method vehiculeMethod = VehiculeSchedulerService.class.getMethod("cloturerLocationsTerminees");
        Scheduled vehiculeScheduled = vehiculeMethod.getAnnotation(Scheduled.class);
        assertThat(vehiculeScheduled).isNotNull();
        assertThat(vehiculeScheduled.cron()).isEqualTo("0 0 1 * * *");

        CronExpression vehiculeCron = CronExpression.parse(vehiculeScheduled.cron());
        LocalDateTime prochaineExecution = vehiculeCron.next(LocalDateTime.of(2026, 12, 2, 0, 30));
        assertThat(prochaineExecution).isEqualTo(LocalDateTime.of(2026, 12, 2, 1, 0));
    }

    @Test
    @DisplayName("ContratSchedulerService identifie les contrats arrivant à échéance sous 48h")
    void identifierContratsArrivantAEcheance_48h() {
        LocalDate ref = LocalDate.of(2026, 12, 2);
        Client client = new Client(1L, "Ben Ali", "Nour", "nour@test.tn", null, null, ref, null);
        Vehicule vehicule = new Vehicule(2L, "210-TN-9999", "Kia", "Rio",
                CategorieVehicule.CITADINE, new BigDecimal("85.00"), StatutVehicule.LOUE,
                null, List.of(), null);
        Contrat contrat = new Contrat(10L, ref.minusDays(3), new BigDecimal("425.00"), true, null, List.of());
        Reservation reservation = new Reservation(20L, ref.minusDays(3), ref.plusDays(2),
                StatutReservation.CONFIRMEE, client, vehicule, contrat);
        contrat.setReservation(reservation);

        when(contratRepository.findContratsArrivantAEcheance(
                eq(ref),
                eq(ref.plusDays(2)),
                eq(List.of(StatutReservation.ANNULEE, StatutReservation.TERMINEE))))
                .thenReturn(List.of(contrat));

        List<ContratDTO> result = contratSchedulerService.identifierContratsArrivantAEcheance(ref);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIdContrat()).isEqualTo(10L);
        assertThat(result.get(0).getMontantTotal()).isEqualByComparingTo("425.00");
    }

    @Test
    @DisplayName("VehiculeSchedulerService clôture la réservation (TERMINEE) et remet le véhicule à DISPONIBLE")
    void cloturerLocationsTerminees_remetVehiculeDisponible() {
        LocalDate ref = LocalDate.of(2026, 12, 2);
        Vehicule vehicule = new Vehicule(5L, "180-TN-2222", "Renault", "Clio",
                CategorieVehicule.CITADINE, new BigDecimal("80.00"), StatutVehicule.LOUE,
                null, List.of(), null);
        Reservation reservation = new Reservation(12L, ref.minusDays(4), ref.minusDays(1),
                StatutReservation.CONFIRMEE, null, vehicule, null);

        when(reservationRepository.findLocationsTerminees(StatutReservation.CONFIRMEE, ref))
                .thenReturn(List.of(reservation));
        when(reservationRepository
                .existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndIdReservationNot(
                        5L, StatutReservation.CONFIRMEE, ref, ref, 12L))
                .thenReturn(false);

        int count = vehiculeSchedulerService.cloturerLocationsTerminees(ref);

        assertThat(count).isEqualTo(1);
        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(vehicule.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);
        verify(vehiculeRepository).save(vehicule);
        verify(reservationRepository).save(reservation);
    }

    @Test
    @DisplayName("VehiculeSchedulerService préserve le statut MAINTENANCE du véhicule tout en clôturant la location")
    void cloturerLocationsTerminees_preserveMaintenance() {
        LocalDate ref = LocalDate.of(2026, 12, 2);
        Vehicule vehicule = new Vehicule(6L, "181-TN-3333", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("85.00"), StatutVehicule.MAINTENANCE,
                null, List.of(), null);
        Reservation reservation = new Reservation(13L, ref.minusDays(3), ref.minusDays(1),
                StatutReservation.CONFIRMEE, null, vehicule, null);

        when(reservationRepository.findLocationsTerminees(StatutReservation.CONFIRMEE, ref))
                .thenReturn(List.of(reservation));
        when(reservationRepository
                .existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndIdReservationNot(
                        6L, StatutReservation.CONFIRMEE, ref, ref, 13L))
                .thenReturn(false);

        int count = vehiculeSchedulerService.cloturerLocationsTerminees(ref);

        assertThat(count).isEqualTo(1);
        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(vehicule.getStatut()).isEqualTo(StatutVehicule.MAINTENANCE);
        verify(vehiculeRepository, never()).save(any());
        verify(reservationRepository).save(reservation);
    }

    @Test
    @DisplayName("VehiculeSchedulerService laisse le véhicule LOUE si une autre réservation CONFIRMEE est en cours")
    void cloturerLocationsTerminees_autreLocationActive() {
        LocalDate ref = LocalDate.of(2026, 12, 2);
        Vehicule vehicule = new Vehicule(7L, "182-TN-4444", "Volkswagen", "Polo",
                CategorieVehicule.CITADINE, new BigDecimal("95.00"), StatutVehicule.LOUE,
                null, List.of(), null);
        Reservation reservation = new Reservation(14L, ref.minusDays(5), ref.minusDays(1),
                StatutReservation.CONFIRMEE, null, vehicule, null);

        when(reservationRepository.findLocationsTerminees(StatutReservation.CONFIRMEE, ref))
                .thenReturn(List.of(reservation));
        when(reservationRepository
                .existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndIdReservationNot(
                        7L, StatutReservation.CONFIRMEE, ref, ref, 14L))
                .thenReturn(true);

        int count = vehiculeSchedulerService.cloturerLocationsTerminees(ref);

        assertThat(count).isEqualTo(1);
        assertThat(reservation.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(vehicule.getStatut()).isEqualTo(StatutVehicule.LOUE);
        verify(vehiculeRepository, never()).save(any());
        verify(reservationRepository).save(reservation);
    }
}
