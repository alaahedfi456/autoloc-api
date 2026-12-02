package tn.esprit.autoloc.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AffectationControllerUnitTests {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private MockMvc mockMvcReservation;
    private MockMvc mockMvcVehicule;
    private MockMvc mockMvcMaintenance;
    private MockMvc mockMvcContrat;

    @Mock
    private IReservationService reservationService;
    @Mock
    private IVehiculeService vehiculeService;
    @Mock
    private IMaintenanceService maintenanceService;
    @Mock
    private IContratService contratService;

    @BeforeEach
    void setUp() {
        GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();
        mockMvcReservation = MockMvcBuilders.standaloneSetup(new ReservationController(reservationService))
                .setControllerAdvice(exceptionHandler)
                .build();
        mockMvcVehicule = MockMvcBuilders.standaloneSetup(new VehiculeController(vehiculeService))
                .setControllerAdvice(exceptionHandler)
                .build();
        mockMvcMaintenance = MockMvcBuilders.standaloneSetup(new MaintenanceController(maintenanceService))
                .setControllerAdvice(exceptionHandler)
                .build();
        mockMvcContrat = MockMvcBuilders.standaloneSetup(new ContratController(contratService))
                .setControllerAdvice(exceptionHandler)
                .build();
    }

    @Test
    @DisplayName("PUT /reservations/{id}/client retourne 200 avec ReservationResponseDTO")
    void testAffecterReservationAClient_200() throws Exception {
        ClientDTO clientDTO = new ClientDTO(5L, "Ben Salah", "Ali", "ali@test.tn", null, null, LocalDate.now());
        ReservationResponseDTO response = new ReservationResponseDTO(
                1L, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 15),
                StatutReservation.CONFIRMEE, clientDTO, null, null);

        when(reservationService.affecterReservationAClient(1L, "Ben Salah", "Ali")).thenReturn(response);

        mockMvcReservation.perform(put("/reservations/1/client")
                        .param("nom", "Ben Salah")
                        .param("prenom", "Ali"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idReservation", is(1)))
                .andExpect(jsonPath("$.client.idClient", is(5)))
                .andExpect(jsonPath("$.client.nom", is("Ben Salah")));
    }

    @Test
    @DisplayName("PUT /reservations/{id}/client sans paramètre retourne 400")
    void testAffecterReservationAClient_ParamManquant_400() throws Exception {
        mockMvcReservation.perform(put("/reservations/1/client")
                        .param("nom", "Ben Salah"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.message", containsString("prenom")));
    }

    @Test
    @DisplayName("PUT /vehicules/{idVehicule}/equipements/{idEquipement} retourne 200 avec VehiculeDTO")
    void testAffecterVehiculeAEquipement_200() throws Exception {
        VehiculeDTO dto = new VehiculeDTO(2L, "210-TN-8899", "Volkswagen", "Golf 8",
                CategorieVehicule.BERLINE, new BigDecimal("120.00"), StatutVehicule.DISPONIBLE,
                null, List.of(new EquipementDTO(3L, "GPS")));

        when(vehiculeService.affecterVehiculeAEquipement(2L, 3L)).thenReturn(dto);

        mockMvcVehicule.perform(put("/vehicules/2/equipements/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule", is(2)))
                .andExpect(jsonPath("$.equipements", hasSize(1)))
                .andExpect(jsonPath("$.equipements[0].libelle", is("GPS")));
    }

    @Test
    @DisplayName("PUT /maintenances/affecter-vehicule retourne 200 avec VehiculeDTO en MAINTENANCE")
    void testAffecterMaintenanceAvehicule_200() throws Exception {
        VehiculeDTO dto = new VehiculeDTO(4L, "199-TN-1000", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("90.00"), StatutVehicule.MAINTENANCE,
                null, List.of());

        when(maintenanceService.affecterMaintenanceAvehicule("Vidange", "199-TN-1000")).thenReturn(dto);

        mockMvcMaintenance.perform(put("/maintenances/affecter-vehicule")
                        .param("description", "Vidange")
                        .param("immatriculation", "199-TN-1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule", is(4)))
                .andExpect(jsonPath("$.statut", is("MAINTENANCE")));
    }

    @Test
    @DisplayName("PUT /maintenances/affecter-vehicule véhicule absent retourne 404")
    void testAffecterMaintenanceAvehicule_404() throws Exception {
        when(maintenanceService.affecterMaintenanceAvehicule("Vidange", "000-TN-000"))
                .thenThrow(new ResourceNotFoundException("Vehicule introuvable avec l'immatriculation '000-TN-000'"));

        mockMvcMaintenance.perform(put("/maintenances/affecter-vehicule")
                        .param("description", "Vidange")
                        .param("immatriculation", "000-TN-000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut", is(404)));
    }

    @Test
    @DisplayName("PUT /contrats/affecter-reservation retourne 200 avec ContratDTO")
    void testAffecterContratAReservation_200() throws Exception {
        LocalDate dateSignature = LocalDate.of(2026, 12, 1);
        LocalDate dateDebut = LocalDate.of(2026, 12, 5);
        LocalDate dateFin = LocalDate.of(2026, 12, 10);

        ContratDTO dto = new ContratDTO(7L, dateSignature, new BigDecimal("500.00"), true, List.of());
        when(contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin)).thenReturn(dto);

        mockMvcContrat.perform(put("/contrats/affecter-reservation")
                        .param("dateSignature", "2026-12-01")
                        .param("dateDebut", "2026-12-05")
                        .param("dateFin", "2026-12-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat", is(7)))
                .andExpect(jsonPath("$.valide", is(true)));
    }

    @Test
    @DisplayName("POST /reservations/avec-contrat retourne 201 avec ReservationResponseDTO")
    void testCreerReservationEtContratAssocie_201() throws Exception {
        ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
        request.setDateDebut(LocalDate.of(2026, 12, 10));
        request.setDateFin(LocalDate.of(2026, 12, 15));
        request.setStatut(StatutReservation.CONFIRMEE);
        request.setDateSignature(LocalDate.of(2026, 12, 2));
        request.setMontantTotal(new BigDecimal("450.00"));
        request.setValide(true);

        ContratDTO contratDTO = new ContratDTO(9L, request.getDateSignature(), request.getMontantTotal(), true, List.of());
        ReservationResponseDTO response = new ReservationResponseDTO(
                11L, request.getDateDebut(), request.getDateFin(),
                StatutReservation.CONFIRMEE, null, null, contratDTO);

        when(reservationService.creerReservationEtContratAssocie(any())).thenReturn(response);

        mockMvcReservation.perform(post("/reservations/avec-contrat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idReservation", is(11)))
                .andExpect(jsonPath("$.contrat.idContrat", is(9)));
    }

    @Test
    @DisplayName("POST /reservations/avec-contrat avec montant négatif retourne 400 (validation DTO)")
    void testCreerReservationEtContratAssocie_Validation400() throws Exception {
        ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
        request.setDateDebut(LocalDate.of(2026, 12, 10));
        request.setDateFin(LocalDate.of(2026, 12, 15));
        request.setDateSignature(LocalDate.of(2026, 12, 2));
        request.setMontantTotal(new BigDecimal("-50.00"));

        mockMvcReservation.perform(post("/reservations/avec-contrat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.erreurs.montantTotal", notNullValue()));
    }
}
