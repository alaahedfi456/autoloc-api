package tn.esprit.autoloc.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO représentant une opération de maintenance d'un véhicule")
public class MaintenanceDTO {

    @Schema(description = "Identifiant unique de la fiche de maintenance", example = "1")
    private Long idMaintenance;

    @NotNull(message = "La date de début est obligatoire")
    @Schema(description = "Date de début d'intervention", example = "2026-11-01", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Schema(description = "Date de fin d'intervention", example = "2026-11-03", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateFin;

    @NotBlank(message = "La description de la maintenance est obligatoire")
    @Size(min = 3, max = 500, message = "La description doit comporter entre 3 et 500 caractères")
    @Schema(description = "Détail de l'opération réalisée", example = "Vidange complète et changement des filtres", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Valid
    @Schema(description = "Véhicule pris en charge pour la maintenance")
    private VehiculeDTO vehicule;

    public MaintenanceDTO(Long idMaintenance) {
        this.idMaintenance = idMaintenance;
    }

    @Schema(description = "Identifiant du véhicule associé", example = "1")
    public Long getIdVehicule() {
        return vehicule != null ? vehicule.getIdVehicule() : null;
    }

    @JsonProperty("idVehicule")
    public void setIdVehicule(Long idVehicule) {
        if (idVehicule != null) {
            if (this.vehicule == null) {
                this.vehicule = new VehiculeDTO(idVehicule);
            } else {
                this.vehicule.setIdVehicule(idVehicule);
            }
        }
    }
}
