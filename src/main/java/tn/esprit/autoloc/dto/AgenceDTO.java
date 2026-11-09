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
@Schema(description = "DTO représentant une agence de location")
public class AgenceDTO {

    @Schema(description = "Identifiant unique de l'agence", example = "1")
    private Long idAgence;

    @NotBlank(message = "Le nom de l'agence est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom de l'agence doit comporter entre 2 et 100 caractères")
    @Schema(description = "Nom de l'agence", example = "Agence Tunis Centre", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nom;

    @NotBlank(message = "La ville de l'agence est obligatoire")
    @Size(min = 2, max = 50, message = "La ville doit comporter entre 2 et 50 caractères")
    @Schema(description = "Ville de l'agence", example = "Tunis", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ville;

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    @Schema(description = "Adresse postale de l'agence", example = "Avenue Habib Bourguiba")
    private String adresse;

    @Size(max = 20, message = "Le numéro de téléphone ne doit pas dépasser 20 caractères")
    @Schema(description = "Numéro de téléphone de contact", example = "+21671000111")
    private String telephone;

    public AgenceDTO(Long idAgence) {
        this.idAgence = idAgence;
    }
}
