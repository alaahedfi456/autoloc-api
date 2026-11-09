package tn.esprit.autoloc.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO représentant une réservation de véhicule")
public class ReservationDTO {

    @Schema(description = "Identifiant unique de la réservation", example = "1")
    private Long idReservation;

    @NotNull(message = "La date de début est obligatoire")
    @Schema(description = "Date de début de la location", example = "2026-11-10", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Schema(description = "Date de restitution prévue", example = "2026-11-15", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateFin;

    @NotNull(message = "Le statut de la réservation est obligatoire")
    @Schema(description = "Statut (EN_ATTENTE, CONFIRMEE, ANNULEE, TERMINEE)", example = "CONFIRMEE", requiredMode = Schema.RequiredMode.REQUIRED)
    private StatutReservation statut;

    @Valid
    @Schema(description = "Client ayant réservé")
    private ClientDTO client;

    @Valid
    @Schema(description = "Véhicule réservé")
    private VehiculeDTO vehicule;

    @Valid
    @Schema(description = "Contrat associé à la réservation")
    private ContratDTO contrat;

    public ReservationDTO(Long idReservation) {
        this.idReservation = idReservation;
    }

    @Schema(description = "Identifiant du client associé", example = "1")
    public Long getIdClient() {
        return client != null ? client.getIdClient() : null;
    }

    @JsonProperty("idClient")
    public void setIdClient(Long idClient) {
        if (idClient != null) {
            if (this.client == null) {
                this.client = new ClientDTO(idClient);
            } else {
                this.client.setIdClient(idClient);
            }
        }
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

    @Schema(description = "Identifiant du contrat associé", example = "1")
    public Long getIdContrat() {
        return contrat != null ? contrat.getIdContrat() : null;
    }

    @JsonProperty("idContrat")
    public void setIdContrat(Long idContrat) {
        if (idContrat != null) {
            if (this.contrat == null) {
                this.contrat = new ContratDTO(idContrat);
            } else {
                this.contrat.setIdContrat(idContrat);
            }
        }
    }
}
