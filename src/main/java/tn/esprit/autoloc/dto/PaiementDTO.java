package tn.esprit.autoloc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.ModePaiement;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO représentant un paiement effectué pour un contrat")
public class PaiementDTO {

    @Schema(description = "Identifiant unique du paiement", example = "1")
    private Long idPaiement;

    @NotNull(message = "Le montant du paiement est obligatoire")
    @Positive(message = "Le montant du paiement doit être strictement positif")
    @Schema(description = "Montant réglé", example = "150.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal montant;

    @NotNull(message = "La date du paiement est obligatoire")
    @Schema(description = "Date d'encaissement du paiement", example = "2026-11-02", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate datePaiement;

    @NotNull(message = "Le mode de paiement est obligatoire")
    @Schema(description = "Moyen de règlement (CARTE, ESPECES, VIREMENT)", example = "CARTE", requiredMode = Schema.RequiredMode.REQUIRED)
    private ModePaiement modePaiement;

    @Schema(description = "Identifiant du contrat rattaché", example = "1")
    private Long idContrat;

    public PaiementDTO(Long idPaiement) {
        this.idPaiement = idPaiement;
    }
}
