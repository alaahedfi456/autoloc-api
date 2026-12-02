package tn.esprit.autoloc.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.PaiementDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class AffectationEndpointsIntegrationTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IEquipementRepository equipementRepository;

    @Autowired
    private IMaintenanceRepository maintenanceRepository;

    @Autowired
    private IContratRepository contratRepository;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    @DisplayName("PUT /reservations/{id}/client affecte la réservation au client et renvoie ReservationResponseDTO")
    void testAffecterReservationAClient() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        Client client = new Client();
        client.setNom("Nom" + suffix);
        client.setPrenom("Prenom" + suffix);
        client.setEmail("client." + suffix + "@test.tn");
        client.setDateInscription(LocalDate.now());
        client = clientRepository.save(client);

        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2026, 12, 10));
        reservation.setDateFin(LocalDate.of(2026, 12, 12));
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        reservation = reservationRepository.save(reservation);

        mockMvc.perform(put("/reservations/{id}/client", reservation.getIdReservation())
                        .param("nom", client.getNom())
                        .param("prenom", client.getPrenom()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idReservation", is(reservation.getIdReservation().intValue())))
                .andExpect(jsonPath("$.client.idClient", is(client.getIdClient().intValue())))
                .andExpect(jsonPath("$.client.nom", is(client.getNom())));
    }

    @Test
    @DisplayName("PUT /vehicules/{idVehicule}/equipements/{idEquipement} affecte l'équipement au véhicule")
    void testAffecterVehiculeAEquipement() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("999-" + suffix);
        vehicule.setMarque("Renault");
        vehicule.setModele("Clio");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("85.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule = vehiculeRepository.save(vehicule);

        Equipement equipement = new Equipement();
        equipement.setLibelle("Siège Bébé " + suffix);
        equipement = equipementRepository.save(equipement);

        mockMvc.perform(put("/vehicules/{idVehicule}/equipements/{idEquipement}",
                        vehicule.getIdVehicule(), equipement.getIdEquipement()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule", is(vehicule.getIdVehicule().intValue())))
                .andExpect(jsonPath("$.equipements", hasSize(1)))
                .andExpect(jsonPath("$.equipements[0].idEquipement", is(equipement.getIdEquipement().intValue())));
    }

    @Test
    @DisplayName("PUT /maintenances/affecter-vehicule affecte la maintenance et met le véhicule en MAINTENANCE")
    void testAffecterMaintenanceAvehicule() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("888-" + suffix);
        vehicule.setMarque("Peugeot");
        vehicule.setModele("308");
        vehicule.setCategorie(CategorieVehicule.BERLINE);
        vehicule.setTarifJournalier(new BigDecimal("110.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule = vehiculeRepository.save(vehicule);

        Maintenance maintenance = new Maintenance();
        maintenance.setDateDebut(LocalDate.of(2026, 12, 3));
        maintenance.setDateFin(LocalDate.of(2026, 12, 4));
        maintenance.setDescription("Révision freins " + suffix);
        maintenanceRepository.save(maintenance);

        mockMvc.perform(put("/maintenances/affecter-vehicule")
                        .param("description", maintenance.getDescription())
                        .param("immatriculation", vehicule.getImmatriculation()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule", is(vehicule.getIdVehicule().intValue())))
                .andExpect(jsonPath("$.statut", is("MAINTENANCE")));
    }

    @Test
    @DisplayName("PUT /contrats/affecter-reservation lie le contrat et la réservation selon leurs dates")
    void testAffecterContratAReservation() throws Exception {
        LocalDate dateSignature = LocalDate.of(2028, 1, 10);
        LocalDate dateDebut = LocalDate.of(2028, 2, 1);
        LocalDate dateFin = LocalDate.of(2028, 2, 5);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(new BigDecimal("420.00"));
        contrat.setValide(true);
        contrat = contratRepository.save(contrat);

        Reservation reservation = new Reservation();
        reservation.setDateDebut(dateDebut);
        reservation.setDateFin(dateFin);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservationRepository.save(reservation);

        mockMvc.perform(put("/contrats/affecter-reservation")
                        .param("dateSignature", dateSignature.toString())
                        .param("dateDebut", dateDebut.toString())
                        .param("dateFin", dateFin.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat", is(contrat.getIdContrat().intValue())))
                .andExpect(jsonPath("$.montantTotal", is(420.00)));
    }

    @Test
    @DisplayName("POST /reservations/avec-contrat crée la réservation et le contrat associé en HTTP 201")
    void testCreerReservationEtContratAssocie() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        Client client = new Client();
        client.setNom("Client" + suffix);
        client.setPrenom("Test");
        client.setEmail("avec.contrat." + suffix + "@test.tn");
        client.setDateInscription(LocalDate.now());
        client = clientRepository.save(client);

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("777-" + suffix);
        vehicule.setMarque("Hyundai");
        vehicule.setModele("i20");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("95.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule = vehiculeRepository.save(vehicule);

        PaiementDTO paiementDTO = new PaiementDTO();
        paiementDTO.setMontant(new BigDecimal("190.00"));
        paiementDTO.setDatePaiement(LocalDate.of(2026, 12, 2));
        paiementDTO.setModePaiement(ModePaiement.CARTE);

        ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
        request.setDateDebut(LocalDate.of(2026, 12, 15));
        request.setDateFin(LocalDate.of(2026, 12, 17));
        request.setStatut(StatutReservation.CONFIRMEE);
        request.setIdClient(client.getIdClient());
        request.setIdVehicule(vehicule.getIdVehicule());
        request.setDateSignature(LocalDate.of(2026, 12, 2));
        request.setMontantTotal(new BigDecimal("190.00"));
        request.setValide(true);
        request.setPaiements(List.of(paiementDTO));

        mockMvc.perform(post("/reservations/avec-contrat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idReservation", greaterThan(0)))
                .andExpect(jsonPath("$.statut", is("CONFIRMEE")))
                .andExpect(jsonPath("$.client.idClient", is(client.getIdClient().intValue())))
                .andExpect(jsonPath("$.vehicule.idVehicule", is(vehicule.getIdVehicule().intValue())))
                .andExpect(jsonPath("$.contrat.idContrat", greaterThan(0)))
                .andExpect(jsonPath("$.contrat.paiements", hasSize(1)));
    }

    @Test
    @DisplayName("POST /reservations/avec-contrat avec dateFin antérieure à dateDebut renvoie HTTP 400")
    void testCreerReservationEtContratAssocie_DatesInvalides() throws Exception {
        ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
        request.setDateDebut(LocalDate.of(2026, 12, 20));
        request.setDateFin(LocalDate.of(2026, 12, 15));
        request.setDateSignature(LocalDate.of(2026, 12, 2));
        request.setMontantTotal(new BigDecimal("200.00"));

        mockMvc.perform(post("/reservations/avec-contrat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.message", containsString("antérieure")));
    }
}
