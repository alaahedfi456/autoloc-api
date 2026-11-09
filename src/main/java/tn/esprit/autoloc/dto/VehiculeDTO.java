package tn.esprit.autoloc.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO représentant un véhicule du parc")
public class VehiculeDTO {

    @Schema(description = "Identifiant unique du véhicule", example = "1")
    private Long idVehicule;

    @NotBlank(message = "L'immatriculation est obligatoire")
    @Size(min = 3, max = 20, message = "L'immatriculation doit comporter entre 3 et 20 caractères")
    @Schema(description = "Numéro d'immatriculation unique", example = "210-TN-8899", requiredMode = Schema.RequiredMode.REQUIRED)
    private String immatriculation;

    @NotBlank(message = "La marque est obligatoire")
    @Size(min = 2, max = 50, message = "La marque doit comporter entre 2 et 50 caractères")
    @Schema(description = "Marque du constructeur", example = "Volkswagen", requiredMode = Schema.RequiredMode.REQUIRED)
    private String marque;

    @NotBlank(message = "Le modèle est obligatoire")
    @Size(min = 1, max = 50, message = "Le modèle doit comporter entre 1 et 50 caractères")
    @Schema(description = "Modèle commercial", example = "Golf 8", requiredMode = Schema.RequiredMode.REQUIRED)
    private String modele;

    @NotNull(message = "La catégorie du véhicule est obligatoire")
    @Schema(description = "Catégorie (CITADINE, BERLINE, SUV, UTILITAIRE)", example = "BERLINE", requiredMode = Schema.RequiredMode.REQUIRED)
    private CategorieVehicule categorie;

    @NotNull(message = "Le tarif journalier est obligatoire")
    @PositiveOrZero(message = "Le tarif journalier du véhicule ne peut pas être négatif")
    @Schema(description = "Tarif de location par jour", example = "120.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal tarifJournalier;

    @NotNull(message = "Le statut du véhicule est obligatoire")
    @Schema(description = "Statut (DISPONIBLE, LOUE, MAINTENANCE)", example = "DISPONIBLE", requiredMode = Schema.RequiredMode.REQUIRED)
    private StatutVehicule statut;

    @Valid
    @Schema(description = "Agence propriétaire du véhicule")
    private AgenceDTO agence;

    @Schema(description = "Liste des équipements installés sur le véhicule")
    private List<@Valid EquipementDTO> equipements = new ArrayList<>();

    public VehiculeDTO(Long idVehicule) {
        this.idVehicule = idVehicule;
    }

    @Schema(description = "Identifiant de l'agence de rattachement", example = "1")
    public Long getIdAgence() {
        return agence != null ? agence.getIdAgence() : null;
    }

    @JsonProperty("idAgence")
    public void setIdAgence(Long idAgence) {
        if (idAgence != null) {
            if (this.agence == null) {
                this.agence = new AgenceDTO(idAgence);
            } else {
                this.agence.setIdAgence(idAgence);
            }
        }
    }
}
