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
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class Atelier6ValidationAndDtoTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    // ==========================================
    // 1. TESTS DE VALIDATION - CODES HTTP 400
    // ==========================================

    @Test
    @DisplayName("POST /clients avec nom vide, email invalide et date future doit renvoyer HTTP 400 avec erreurs détaillées")
    void testCreateClientInvalide_DoitRenvoyer400() throws Exception {
        ClientDTO dto = new ClientDTO();
        dto.setNom(""); // @NotBlank
        dto.setPrenom("Ali");
        dto.setEmail("email-invalide"); // @Email
        dto.setDateInscription(LocalDate.now().plusDays(10)); // @PastOrPresent violé

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.horodatage", notNullValue()))
                .andExpect(jsonPath("$.erreurs.nom", notNullValue()))
                .andExpect(jsonPath("$.erreurs.email", notNullValue()))
                .andExpect(jsonPath("$.erreurs.dateInscription", notNullValue()));
    }

    @Test
    @DisplayName("POST /agences avec nom vide doit renvoyer HTTP 400")
    void testCreateAgenceInvalide_DoitRenvoyer400() throws Exception {
        AgenceDTO dto = new AgenceDTO();
        dto.setNom(""); // @NotBlank
        dto.setVille("Tunis");

        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.erreurs.nom", notNullValue()));
    }

    @Test
    @DisplayName("POST /vehicules avec tarif journalier négatif doit renvoyer HTTP 400")
    void testCreateVehiculeTarifNegatif_DoitRenvoyer400() throws Exception {
        VehiculeDTO dto = new VehiculeDTO();
        dto.setImmatriculation("299-TN-1234");
        dto.setMarque("Renault");
        dto.setModele("Clio");
        dto.setCategorie(CategorieVehicule.CITADINE);
        dto.setTarifJournalier(new BigDecimal("-45.00")); // @PositiveOrZero violé
        dto.setStatut(StatutVehicule.DISPONIBLE);

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.erreurs.tarifJournalier", notNullValue()));
    }

    @Test
    @DisplayName("POST /contrats avec montant total négatif doit renvoyer HTTP 400")
    void testCreateContratMontantNegatif_DoitRenvoyer400() throws Exception {
        ContratDTO dto = new ContratDTO();
        dto.setDateSignature(LocalDate.now());
        dto.setMontantTotal(new BigDecimal("-150.00")); // @PositiveOrZero violé
        dto.setValide(true);

        mockMvc.perform(post("/contrats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.erreurs.montantTotal", notNullValue()));
    }

    @Test
    @DisplayName("POST /equipements avec libellé vide doit renvoyer HTTP 400")
    void testCreateEquipementLibelleVide_DoitRenvoyer400() throws Exception {
        EquipementDTO dto = new EquipementDTO();
        dto.setLibelle(""); // @NotBlank violé

        mockMvc.perform(post("/equipements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.erreurs.libelle", notNullValue()));
    }

    @Test
    @DisplayName("POST /employes avec rôle manquant doit renvoyer HTTP 400")
    void testCreateEmployeRoleManquant_DoitRenvoyer400() throws Exception {
        EmployeDTO dto = new EmployeDTO();
        dto.setNom("Gharbi");
        dto.setPrenom("Karim");
        dto.setRole(null); // @NotNull violé

        mockMvc.perform(post("/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.erreurs.role", notNullValue()));
    }

    @Test
    @DisplayName("POST /reservations avec date de fin antérieure doit renvoyer HTTP 400 (règle métier)")
    void testCreateReservationDatesIncoherentes_DoitRenvoyer400() throws Exception {
        ReservationDTO dto = new ReservationDTO();
        dto.setDateDebut(LocalDate.of(2026, 12, 10));
        dto.setDateFin(LocalDate.of(2026, 12, 5)); // dateFin < dateDebut
        dto.setStatut(StatutReservation.EN_ATTENTE);

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.message", containsString("antérieure")));
    }

    @Test
    @DisplayName("POST /contrats avec identifiant fourni doit renvoyer HTTP 400")
    void testCreateContratAvecId_DoitRenvoyer400() throws Exception {
        ContratDTO dto = new ContratDTO();
        dto.setIdContrat(99L);
        dto.setDateSignature(LocalDate.now());
        dto.setMontantTotal(new BigDecimal("300.00"));
        dto.setValide(true);

        mockMvc.perform(post("/contrats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut", is(400)))
                .andExpect(jsonPath("$.message", containsString("identifiant")));
    }

    // ==========================================
    // 2. TESTS DE CRÉATION VALIDE - CODES HTTP 201 ET DTO
    // ==========================================

    @Test
    @DisplayName("POST /agences avec données valides doit créer l'agence et renvoyer HTTP 201 avec AgenceDTO")
    void testCreateAgenceValide_DoitRenvoyer201() throws Exception {
        AgenceDTO dto = new AgenceDTO();
        dto.setNom("Agence Sousse Ville");
        dto.setVille("Sousse");
        dto.setAdresse("Boulevard 14 Janvier");
        dto.setTelephone("+21673000222");

        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAgence", greaterThan(0)))
                .andExpect(jsonPath("$.nom", is("Agence Sousse Ville")))
                .andExpect(jsonPath("$.ville", is("Sousse")));
    }

    @Test
    @DisplayName("POST /clients avec données valides doit créer le client et renvoyer HTTP 201 avec ClientDTO")
    void testCreateClientValide_DoitRenvoyer201() throws Exception {
        ClientDTO dto = new ClientDTO();
        dto.setNom("Masmoudi");
        dto.setPrenom("Yassine");
        dto.setEmail("yassine.masmoudi@example.tn");
        dto.setTelephone("+21622334455");
        dto.setNumPermis("TN-556677");
        dto.setDateInscription(LocalDate.now());

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idClient", greaterThan(0)))
                .andExpect(jsonPath("$.nom", is("Masmoudi")))
                .andExpect(jsonPath("$.email", is("yassine.masmoudi@example.tn")));
    }

    @Test
    @DisplayName("POST /contrats avec paiements imbriqués (cascade) doit persister le contrat et renvoyer les paiements dans le ContratDTO")
    void testCreateContratAvecPaiementsCascade_DoitRenvoyer201() throws Exception {
        ContratDTO dto = new ContratDTO();
        dto.setDateSignature(LocalDate.of(2026, 11, 20));
        dto.setMontantTotal(new BigDecimal("750.00"));
        dto.setValide(true);

        PaiementDTO p1 = new PaiementDTO();
        p1.setMontant(new BigDecimal("250.00"));
        p1.setDatePaiement(LocalDate.of(2026, 11, 20));
        p1.setModePaiement(ModePaiement.CARTE);

        PaiementDTO p2 = new PaiementDTO();
        p2.setMontant(new BigDecimal("500.00"));
        p2.setDatePaiement(LocalDate.of(2026, 11, 25));
        p2.setModePaiement(ModePaiement.VIREMENT);

        dto.setPaiements(List.of(p1, p2));

        mockMvc.perform(post("/contrats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idContrat", greaterThan(0)))
                .andExpect(jsonPath("$.paiements", hasSize(2)))
                .andExpect(jsonPath("$.paiements[0].idPaiement", greaterThan(0)));
    }

    // ==========================================
    // 3. TESTS DE RESSOURCE INTROUVABLE - CODE HTTP 404
    // ==========================================

    @Test
    @DisplayName("GET /clients/99999 doit renvoyer HTTP 404 Not Found")
    void testGetClientInexistant_DoitRenvoyer404() throws Exception {
        mockMvc.perform(get("/clients/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut", is(404)))
                .andExpect(jsonPath("$.message", containsString("Client introuvable")))
                .andExpect(jsonPath("$.horodatage", notNullValue()));
    }

    @Test
    @DisplayName("GET /vehicules/99999 doit renvoyer HTTP 404 Not Found")
    void testGetVehiculeInexistant_DoitRenvoyer404() throws Exception {
        mockMvc.perform(get("/vehicules/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut", is(404)))
                .andExpect(jsonPath("$.message", containsString("Vehicule introuvable")));
    }

    @Test
    @DisplayName("DELETE /agences/99999 doit renvoyer HTTP 404 Not Found")
    void testDeleteAgenceInexistante_DoitRenvoyer404() throws Exception {
        mockMvc.perform(delete("/agences/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut", is(404)))
                .andExpect(jsonPath("$.message", containsString("Agence introuvable")));
    }

    // ==========================================
    // 4. TEST DE LECTURE SEULE ET METHOD NOT ALLOWED
    // ==========================================

    @Test
    @DisplayName("POST /paiements doit renvoyer HTTP 405 Method Not Allowed")
    void testPostPaiement_DoitRenvoyer405() throws Exception {
        PaiementDTO dto = new PaiementDTO();
        dto.setMontant(new BigDecimal("100.00"));
        dto.setDatePaiement(LocalDate.now());
        dto.setModePaiement(ModePaiement.CARTE);

        mockMvc.perform(post("/paiements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.statut", is(405)));
    }
}
