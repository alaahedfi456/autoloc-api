package tn.esprit.autoloc.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MapperUnitTests {

    private AgenceMapper agenceMapper;
    private ClientMapper clientMapper;
    private EquipementMapper equipementMapper;
    private PaiementMapper paiementMapper;
    private ContratMapper contratMapper;
    private EmployeMapper employeMapper;
    private VehiculeMapper vehiculeMapper;
    private ReservationMapper reservationMapper;
    private MaintenanceMapper maintenanceMapper;

    @BeforeEach
    void setUp() {
        agenceMapper = new AgenceMapper();
        clientMapper = new ClientMapper();
        equipementMapper = new EquipementMapper();
        paiementMapper = new PaiementMapper();
        contratMapper = new ContratMapper(paiementMapper);
        employeMapper = new EmployeMapper(agenceMapper);
        vehiculeMapper = new VehiculeMapper(agenceMapper, equipementMapper);
        reservationMapper = new ReservationMapper(clientMapper, vehiculeMapper, contratMapper);
        maintenanceMapper = new MaintenanceMapper(vehiculeMapper);
    }

    @Test
    @DisplayName("AgenceMapper : toDto et toEntity")
    void testAgenceMapper() {
        Agence agence = new Agence(1L, "Agence Tunis", "Tunis", "Av Habib Bourguiba", "+21671000111", null, null);
        AgenceDTO dto = agenceMapper.toDto(agence);

        assertThat(dto).isNotNull();
        assertThat(dto.getIdAgence()).isEqualTo(1L);
        assertThat(dto.getNom()).isEqualTo("Agence Tunis");

        Agence entity = agenceMapper.toEntity(dto);
        assertThat(entity).isNotNull();
        assertThat(entity.getIdAgence()).isEqualTo(1L);
        assertThat(entity.getNom()).isEqualTo("Agence Tunis");
    }

    @Test
    @DisplayName("ClientMapper : toDto et toEntity")
    void testClientMapper() {
        Client client = new Client(2L, "Ben Salah", "Ali", "ali@test.tn", "+21698123456", "TN123", LocalDate.now(), null);
        ClientDTO dto = clientMapper.toDto(client);

        assertThat(dto).isNotNull();
        assertThat(dto.getIdClient()).isEqualTo(2L);
        assertThat(dto.getEmail()).isEqualTo("ali@test.tn");

        Client entity = clientMapper.toEntity(dto);
        assertThat(entity.getIdClient()).isEqualTo(2L);
        assertThat(entity.getEmail()).isEqualTo("ali@test.tn");
    }

    @Test
    @DisplayName("ContratMapper et PaiementMapper : cascade et référence parente")
    void testContratEtPaiementMapper() {
        ContratDTO contratDTO = new ContratDTO();
        contratDTO.setDateSignature(LocalDate.of(2026, 11, 1));
        contratDTO.setMontantTotal(new BigDecimal("500.00"));
        contratDTO.setValide(true);

        PaiementDTO p1 = new PaiementDTO();
        p1.setMontant(new BigDecimal("200.00"));
        p1.setDatePaiement(LocalDate.of(2026, 11, 1));
        p1.setModePaiement(ModePaiement.CARTE);

        contratDTO.setPaiements(List.of(p1));

        Contrat entity = contratMapper.toEntity(contratDTO);
        assertThat(entity).isNotNull();
        assertThat(entity.getPaiements()).hasSize(1);
        assertThat(entity.getPaiements().get(0).getContrat()).isEqualTo(entity);

        ContratDTO backToDto = contratMapper.toDto(entity);
        assertThat(backToDto).isNotNull();
        assertThat(backToDto.getPaiements()).hasSize(1);
    }

    @Test
    @DisplayName("EmployeMapper : relation avec Agence sans boucle infinie")
    void testEmployeMapper() {
        Agence agence = new Agence(5L, "Agence Sousse", "Sousse", "Rue de la plage", "+21673000111", null, null);
        Employe employe = new Employe(10L, "Trabelsi", "Sami", RoleEmploye.AGENT, agence);

        EmployeDTO dto = employeMapper.toDto(employe);
        assertThat(dto).isNotNull();
        assertThat(dto.getAgence()).isNotNull();
        assertThat(dto.getAgence().getIdAgence()).isEqualTo(5L);
        assertThat(dto.getIdAgence()).isEqualTo(5L);

        Employe entity = employeMapper.toEntity(dto);
        assertThat(entity.getAgence()).isNotNull();
        assertThat(entity.getAgence().getIdAgence()).isEqualTo(5L);
    }

    @Test
    @DisplayName("VehiculeMapper : relation Agence et Equipements sans cycle")
    void testVehiculeMapper() {
        Agence agence = new Agence(1L, "Agence Tunis", "Tunis", "Adresse", "123", null, null);
        Equipement eq = new Equipement(1L, "GPS", null);
        Vehicule vehicule = new Vehicule(1L, "123-TN-456", "Toyota", "Yaris",
                CategorieVehicule.CITADINE, new BigDecimal("80.00"), StatutVehicule.DISPONIBLE,
                agence, List.of(eq), null);

        VehiculeDTO dto = vehiculeMapper.toDto(vehicule);
        assertThat(dto).isNotNull();
        assertThat(dto.getAgence()).isNotNull();
        assertThat(dto.getEquipements()).hasSize(1);

        Vehicule entity = vehiculeMapper.toEntity(dto);
        assertThat(entity.getImmatriculation()).isEqualTo("123-TN-456");
    }

    @Test
    @DisplayName("ReservationMapper : relations Client, Vehicule, Contrat")
    void testReservationMapper() {
        Client client = new Client(1L, "Nom", "Prenom", "email@test.com", "123", "P1", LocalDate.now(), null);
        Vehicule vehicule = new Vehicule(1L, "123-TN-456", "Toyota", "Yaris",
                CategorieVehicule.CITADINE, new BigDecimal("80.00"), StatutVehicule.DISPONIBLE,
                null, null, null);
        Contrat contrat = new Contrat(1L, LocalDate.now(), new BigDecimal("240.00"), true, null, null);

        Reservation res = new Reservation(1L, LocalDate.now(), LocalDate.now().plusDays(3),
                StatutReservation.CONFIRMEE, client, vehicule, contrat);

        ReservationDTO dto = reservationMapper.toDto(res);
        assertThat(dto).isNotNull();
        assertThat(dto.getClient()).isNotNull();
        assertThat(dto.getVehicule()).isNotNull();
        assertThat(dto.getContrat()).isNotNull();

        ReservationResponseDTO responseDto = reservationMapper.toResponseDto(res);
        assertThat(responseDto).isNotNull();
        assertThat(responseDto.getIdReservation()).isEqualTo(1L);
        assertThat(responseDto.getClient()).isNotNull();
        assertThat(responseDto.getVehicule()).isNotNull();
        assertThat(responseDto.getContrat()).isNotNull();
        assertThat(reservationMapper.toResponseDto(null)).isNull();
    }

    @Test
    @DisplayName("MaintenanceMapper : relation Vehicule")
    void testMaintenanceMapper() {
        Vehicule vehicule = new Vehicule(1L, "123-TN-456", "Toyota", "Yaris",
                CategorieVehicule.CITADINE, new BigDecimal("80.00"), StatutVehicule.DISPONIBLE,
                null, null, null);
        Maintenance m = new Maintenance(1L, LocalDate.now(), LocalDate.now().plusDays(2), "Vidange", vehicule);

        MaintenanceDTO dto = maintenanceMapper.toDto(m);
        assertThat(dto).isNotNull();
        assertThat(dto.getVehicule()).isNotNull();
        assertThat(dto.getDescription()).isEqualTo("Vidange");
    }

    @Test
    @DisplayName("Null safety sur tous les mappers")
    void testMappersNullSafety() {
        assertThat(agenceMapper.toDto(null)).isNull();
        assertThat(agenceMapper.toEntity(null)).isNull();
        assertThat(clientMapper.toDto(null)).isNull();
        assertThat(clientMapper.toEntity(null)).isNull();
        assertThat(equipementMapper.toDto(null)).isNull();
        assertThat(equipementMapper.toEntity(null)).isNull();
        assertThat(paiementMapper.toDto(null)).isNull();
        assertThat(paiementMapper.toEntity(null)).isNull();
        assertThat(contratMapper.toDto(null)).isNull();
        assertThat(contratMapper.toEntity(null)).isNull();
        assertThat(employeMapper.toDto(null)).isNull();
        assertThat(employeMapper.toEntity(null)).isNull();
        assertThat(vehiculeMapper.toDto(null)).isNull();
        assertThat(vehiculeMapper.toEntity(null)).isNull();
        assertThat(reservationMapper.toDto(null)).isNull();
        assertThat(reservationMapper.toEntity(null)).isNull();
        assertThat(maintenanceMapper.toDto(null)).isNull();
        assertThat(maintenanceMapper.toEntity(null)).isNull();
    }
}
