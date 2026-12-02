package tn.esprit.autoloc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "DTO de réponse détaillant une réservation avec ses entités associées")
public class ReservationResponseDTO {

    @Schema(description = "Identifiant unique de la réservation", example = "1")
    private Long idReservation;

    @Schema(description = "Date de début de la location", example = "2026-12-10")
    private LocalDate dateDebut;

    @Schema(description = "Date de restitution prévue", example = "2026-12-15")
    private LocalDate dateFin;

    @Schema(description = "Statut de la réservation", example = "CONFIRMEE")
    private StatutReservation statut;

    @Schema(description = "Client associé à la réservation")
    private ClientDTO client;

    @Schema(description = "Véhicule réservé")
    private VehiculeDTO vehicule;

    @Schema(description = "Contrat associé à la réservation")
    private ContratDTO contrat;
}
