package tn.esprit.autoloc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO représentant un équipement optionnel d'un véhicule")
public class EquipementDTO {

    @Schema(description = "Identifiant unique de l'équipement", example = "1")
    private Long idEquipement;

    @NotBlank(message = "Le libellé de l'équipement est obligatoire")
    @Size(min = 2, max = 100, message = "Le libellé de l'équipement doit comporter entre 2 et 100 caractères")
    @Schema(description = "Libellé de l'équipement", example = "Siège Bébé Isofix", requiredMode = Schema.RequiredMode.REQUIRED)
    private String libelle;

    public EquipementDTO(Long idEquipement) {
        this.idEquipement = idEquipement;
    }
}
