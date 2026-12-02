package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.*;
import tn.esprit.autoloc.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AffectationServicesUnitTests {

    @Mock
    private IReservationRepository reservationRepository;
    @Mock
    private IClientRepository clientRepository;
    @Mock
    private IVehiculeRepository vehiculeRepository;
    @Mock
    private IContratRepository contratRepository;
    @Mock
    private IAgenceRepository agenceRepository;
    @Mock
    private IEquipementRepository equipementRepository;
    @Mock
    private IMaintenanceRepository maintenanceRepository;

    private ReservationServiceImpl reservationService;
    private VehiculeServiceImpl vehiculeService;
    private MaintenanceServiceImpl maintenanceService;
    private ContratServiceImpl contratService;

    @BeforeEach
    void setUp() {
        AgenceMapper agenceMapper = new AgenceMapper();
        ClientMapper clientMapper = new ClientMapper();
        EquipementMapper equipementMapper = new EquipementMapper();
        PaiementMapper paiementMapper = new PaiementMapper();
        ContratMapper contratMapper = new ContratMapper(paiementMapper);
        VehiculeMapper vehiculeMapper = new VehiculeMapper(agenceMapper, equipementMapper);
        ReservationMapper reservationMapper = new ReservationMapper(clientMapper, vehiculeMapper, contratMapper);
        MaintenanceMapper maintenanceMapper = new MaintenanceMapper(vehiculeMapper);

        reservationService = new ReservationServiceImpl(
                reservationRepository, clientRepository, vehiculeRepository, contratRepository, reservationMapper, contratMapper);
        vehiculeService = new VehiculeServiceImpl(
                vehiculeRepository, agenceRepository, equipementRepository, vehiculeMapper);
        maintenanceService = new MaintenanceServiceImpl(
                maintenanceRepository, vehiculeRepository, maintenanceMapper, vehiculeMapper);
        contratService = new ContratServiceImpl(
                contratRepository, reservationRepository, contratMapper);
    }

    @Test
    @DisplayName("affecterReservationAClient associe le client trouvé et retourne ReservationResponseDTO")
    void affecterReservationAClient_succes() {
        Client client = new Client(10L, "Ben Salah", "Ali", "ali@test.tn", null, null, LocalDate.now(), null);
        Reservation reservation = new Reservation(1L, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 15),
                StatutReservation.CONFIRMEE, null, null, null);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase("Ben Salah", "Ali")).thenReturn(List.of(client));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservationResponseDTO result = reservationService.affecterReservationAClient(1L, " Ben Salah ", " Ali ");

        assertThat(result).isNotNull();
        assertThat(result.getIdReservation()).isEqualTo(1L);
        assertThat(result.getClient()).isNotNull();
        assertThat(result.getClient().getIdClient()).isEqualTo(10L);
        assertThat(result.getClient().getNom()).isEqualTo("Ben Salah");
    }

    @Test
    @DisplayName("affecterReservationAClient lève ResourceNotFoundException si client absent")
    void affecterReservationAClient_clientIntrouvable() {
        Reservation reservation = new Reservation(1L, LocalDate.now(), LocalDate.now().plusDays(2),
                StatutReservation.EN_ATTENTE, null, null, null);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase("Inconnu", "Test")).thenReturn(List.of());

        assertThatThrownBy(() -> reservationService.affecterReservationAClient(1L, "Inconnu", "Test"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("affecterVehiculeAEquipement ajoute l'équipement sans doublon")
    void affecterVehiculeAEquipement_succesEtIdempotent() {
        Vehicule vehicule = new Vehicule(2L, "210-TN-8899", "Volkswagen", "Golf 8",
                CategorieVehicule.BERLINE, new BigDecimal("120.00"), StatutVehicule.DISPONIBLE,
                null, new ArrayList<>(), null);
        Equipement gps = new Equipement(5L, "GPS", null);

        when(vehiculeRepository.findById(2L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(5L)).thenReturn(Optional.of(gps));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));

        VehiculeDTO first = vehiculeService.affecterVehiculeAEquipement(2L, 5L);
        VehiculeDTO second = vehiculeService.affecterVehiculeAEquipement(2L, 5L);

        assertThat(first.getEquipements()).hasSize(1);
        assertThat(first.getEquipements().get(0).getLibelle()).isEqualTo("GPS");
        assertThat(second.getEquipements()).hasSize(1);
    }

    @Test
    @DisplayName("affecterMaintenanceAvehicule associe la maintenance et passe le véhicule en MAINTENANCE")
    void affecterMaintenanceAvehicule_succes() {
        Vehicule vehicule = new Vehicule(3L, "199-TN-1000", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("90.00"), StatutVehicule.DISPONIBLE,
                null, new ArrayList<>(), null);
        Maintenance maintenance = new Maintenance(7L, LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 4),
                "Vidange complète", null);

        when(vehiculeRepository.findByImmatriculationIgnoreCase("199-TN-1000")).thenReturn(Optional.of(vehicule));
        when(maintenanceRepository.findByDescriptionIgnoreCaseAndVehiculeIsNull("Vidange complète"))
                .thenReturn(List.of(maintenance));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));
        when(maintenanceRepository.save(any(Maintenance.class))).thenAnswer(inv -> inv.getArgument(0));

        VehiculeDTO result = maintenanceService.affecterMaintenanceAvehicule("Vidange complète", "199-TN-1000");

        assertThat(result).isNotNull();
        assertThat(result.getStatut()).isEqualTo(StatutVehicule.MAINTENANCE);
        assertThat(maintenance.getVehicule()).isEqualTo(vehicule);
    }

    @Test
    @DisplayName("affecterContratAReservation associe le contrat à la réservation trouvée")
    void affecterContratAReservation_succes() {
        LocalDate dateSignature = LocalDate.of(2026, 12, 1);
        LocalDate dateDebut = LocalDate.of(2026, 12, 5);
        LocalDate dateFin = LocalDate.of(2026, 12, 10);

        Contrat contrat = new Contrat(4L, dateSignature, new BigDecimal("500.00"), true, null, new ArrayList<>());
        Reservation reservation = new Reservation(8L, dateDebut, dateFin, StatutReservation.CONFIRMEE,
                null, null, null);

        when(contratRepository.findByDateSignatureAndReservationIsNull(dateSignature)).thenReturn(List.of(contrat));
        when(reservationRepository.findByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin))
                .thenReturn(List.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        ContratDTO result = contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);

        assertThat(result).isNotNull();
        assertThat(result.getIdContrat()).isEqualTo(4L);
        assertThat(reservation.getContrat()).isEqualTo(contrat);
        assertThat(contrat.getReservation()).isEqualTo(reservation);
        verify(reservationRepository).save(reservation);
    }

    @Test
    @DisplayName("affecterContratAReservation rejette un contrat déjà lié à une autre réservation")
    void affecterContratAReservation_conflit() {
        LocalDate dateSignature = LocalDate.of(2026, 12, 1);
        LocalDate dateDebut = LocalDate.of(2026, 12, 5);
        LocalDate dateFin = LocalDate.of(2026, 12, 10);

        Reservation autreReservation = new Reservation(99L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2),
                StatutReservation.CONFIRMEE, null, null, null);
        Contrat contrat = new Contrat(4L, dateSignature, new BigDecimal("500.00"), true, autreReservation, new ArrayList<>());
        Reservation cible = new Reservation(8L, dateDebut, dateFin, StatutReservation.CONFIRMEE, null, null, null);

        when(contratRepository.findByDateSignatureAndReservationIsNull(dateSignature)).thenReturn(List.of());
        when(contratRepository.findByDateSignature(dateSignature)).thenReturn(List.of(contrat));
        when(reservationRepository.findByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin))
                .thenReturn(List.of(cible));

        assertThatThrownBy(() -> contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("déjà associé");
    }

    @Test
    @DisplayName("creerReservationEtContratAssocie crée le contrat et la réservation associés")
    void creerReservationEtContratAssocie_succes() {
        Client client = new Client(1L, "Gharbi", "Sami", "sami@test.tn", null, null, LocalDate.now(), null);
        Vehicule vehicule = new Vehicule(2L, "220-TN-1111", "Kia", "Picanto",
                CategorieVehicule.CITADINE, new BigDecimal("70.00"), StatutVehicule.DISPONIBLE,
                null, new ArrayList<>(), null);

        ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
        request.setDateDebut(LocalDate.of(2026, 12, 10));
        request.setDateFin(LocalDate.of(2026, 12, 14));
        request.setStatut(StatutReservation.CONFIRMEE);
        request.setIdClient(1L);
        request.setIdVehicule(2L);
        request.setDateSignature(LocalDate.of(2026, 12, 2));
        request.setMontantTotal(new BigDecimal("280.00"));
        request.setValide(true);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(vehiculeRepository.findById(2L)).thenReturn(Optional.of(vehicule));
        when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> {
            Contrat c = inv.getArgument(0);
            c.setIdContrat(100L);
            return c;
        });
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setIdReservation(200L);
            return r;
        });

        ReservationResponseDTO response = reservationService.creerReservationEtContratAssocie(request);

        assertThat(response).isNotNull();
        assertThat(response.getIdReservation()).isEqualTo(200L);
        assertThat(response.getStatut()).isEqualTo(StatutReservation.CONFIRMEE);
        assertThat(response.getClient().getIdClient()).isEqualTo(1L);
        assertThat(response.getVehicule().getIdVehicule()).isEqualTo(2L);
        assertThat(response.getContrat()).isNotNull();
        assertThat(response.getContrat().getIdContrat()).isEqualTo(100L);
        assertThat(response.getContrat().getMontantTotal()).isEqualByComparingTo("280.00");
    }

    @Test
    @DisplayName("creerReservationEtContratAssocie rejette une dateFin antérieure à dateDebut")
    void creerReservationEtContratAssocie_datesInvalides() {
        ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
        request.setDateDebut(LocalDate.of(2026, 12, 15));
        request.setDateFin(LocalDate.of(2026, 12, 10));
        request.setDateSignature(LocalDate.of(2026, 12, 2));
        request.setMontantTotal(new BigDecimal("100.00"));

        assertThatThrownBy(() -> reservationService.creerReservationEtContratAssocie(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("antérieure");
    }
}
