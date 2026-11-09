package tn.esprit.autoloc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO représentant un contrat de location")
public class ContratDTO {

    @Schema(description = "Identifiant unique du contrat", example = "1")
    private Long idContrat;

    @NotNull(message = "La date de signature est obligatoire")
    @Schema(description = "Date de signature du contrat", example = "2026-11-02", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateSignature;

    @NotNull(message = "Le montant total est obligatoire")
    @PositiveOrZero(message = "Le montant total du contrat ne peut pas être négatif")
    @Schema(description = "Montant total facturé", example = "480.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal montantTotal;

    @Schema(description = "Indique si le contrat est validé", example = "true")
    private boolean valide;

    @Schema(description = "Liste des paiements associés (support de la cascade)")
    private List<@Valid PaiementDTO> paiements = new ArrayList<>();

    public ContratDTO(Long idContrat) {
        this.idContrat = idContrat;
    }
}
