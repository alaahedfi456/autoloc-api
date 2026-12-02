package tn.esprit.autoloc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de requête pour créer simultanément une réservation et son contrat associé")
public class ReservationWithContratRequestDTO {

    @NotNull(message = "La date de début est obligatoire")
    @Schema(description = "Date de début de la location", example = "2026-12-10", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Schema(description = "Date de restitution prévue", example = "2026-12-15", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateFin;

    @Schema(description = "Statut de la réservation (par défaut EN_ATTENTE)", example = "CONFIRMEE")
    private StatutReservation statut;

    @Schema(description = "Identifiant optionnel du client associé", example = "1")
    private Long idClient;

    @Schema(description = "Identifiant optionnel du véhicule associé", example = "1")
    private Long idVehicule;

    @NotNull(message = "La date de signature du contrat est obligatoire")
    @Schema(description = "Date de signature du contrat", example = "2026-12-02", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateSignature;

    @NotNull(message = "Le montant total est obligatoire")
    @PositiveOrZero(message = "Le montant total du contrat ne peut pas être négatif")
    @Schema(description = "Montant total facturé", example = "600.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal montantTotal;

    @Schema(description = "Indique si le contrat est validé", example = "true")
    private boolean valide;

    @Schema(description = "Liste optionnelle des paiements associés au contrat")
    private List<@Valid PaiementDTO> paiements = new ArrayList<>();
}
