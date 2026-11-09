package tn.esprit.autoloc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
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
@Schema(description = "DTO représentant un client")
public class ClientDTO {

    @Schema(description = "Identifiant unique du client", example = "1")
    private Long idClient;

    @NotBlank(message = "Le nom du client est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit comporter entre 2 et 50 caractères")
    @Schema(description = "Nom de famille du client", example = "Ben Salah", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nom;

    @NotBlank(message = "Le prénom du client est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit comporter entre 2 et 50 caractères")
    @Schema(description = "Prénom du client", example = "Ali", requiredMode = Schema.RequiredMode.REQUIRED)
    private String prenom;

    @NotBlank(message = "L'e-mail du client est obligatoire")
    @Email(message = "Format d'e-mail invalide")
    @Size(max = 100, message = "L'e-mail ne doit pas dépasser 100 caractères")
    @Schema(description = "Adresse e-mail unique", example = "ali.bensalah@example.tn", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Size(max = 20, message = "Le numéro de téléphone ne doit pas dépasser 20 caractères")
    @Schema(description = "Numéro de téléphone", example = "+21698123456")
    private String telephone;

    @Size(max = 30, message = "Le numéro de permis ne doit pas dépasser 30 caractères")
    @Schema(description = "Numéro de permis de conduire", example = "TN987654")
    private String numPermis;

    @PastOrPresent(message = "La date d'inscription ne peut pas être dans le futur")
    @Schema(description = "Date d'inscription du client", example = "2026-10-15")
    private LocalDate dateInscription;

    public ClientDTO(Long idClient) {
        this.idClient = idClient;
    }
}
