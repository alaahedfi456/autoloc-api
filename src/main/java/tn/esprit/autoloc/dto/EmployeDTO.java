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
import tn.esprit.autoloc.domain.RoleEmploye;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO représentant un employé")
public class EmployeDTO {

    @Schema(description = "Identifiant unique de l'employé", example = "1")
    private Long idEmploye;

    @NotBlank(message = "Le nom de l'employé est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit comporter entre 2 et 50 caractères")
    @Schema(description = "Nom de l'employé", example = "Trabelsi", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nom;

    @NotBlank(message = "Le prénom de l'employé est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit comporter entre 2 et 50 caractères")
    @Schema(description = "Prénom de l'employé", example = "Sami", requiredMode = Schema.RequiredMode.REQUIRED)
    private String prenom;

    @NotNull(message = "Le rôle/poste de l'employé est obligatoire")
    @Schema(description = "Rôle de l'employé (AGENT, MANAGER)", example = "AGENT", requiredMode = Schema.RequiredMode.REQUIRED)
    private RoleEmploye role;

    @Valid
    @Schema(description = "Agence à laquelle est rattaché l'employé")
    private AgenceDTO agence;

    public EmployeDTO(Long idEmploye) {
        this.idEmploye = idEmploye;
    }

    @Schema(description = "Identifiant de l'agence de rattachement (lecture/écriture pratique)", example = "1")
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
