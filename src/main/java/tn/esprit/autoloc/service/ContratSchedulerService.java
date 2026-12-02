package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContratSchedulerService {

    private static final int DELAI_ECHEANCE_JOURS = 2; // 48 heures
    private static final List<StatutReservation> STATUTS_CLOTURES =
            List.of(StatutReservation.ANNULEE, StatutReservation.TERMINEE);

    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;

    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void verifierContratsArrivantAEcheance() {
        identifierContratsArrivantAEcheance(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<ContratDTO> identifierContratsArrivantAEcheance() {
        return identifierContratsArrivantAEcheance(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<ContratDTO> identifierContratsArrivantAEcheance(LocalDate dateReference) {
        LocalDate debut = dateReference != null ? dateReference : LocalDate.now();
        LocalDate limite = debut.plusDays(DELAI_ECHEANCE_JOURS);

        List<Contrat> contrats = contratRepository.findContratsArrivantAEcheance(debut, limite, STATUTS_CLOTURES);
        if (contrats.isEmpty()) {
            log.info("[Scheduler Contrats 48h] Aucun contrat arrivant à échéance entre le {} et le {}.", debut, limite);
            return List.of();
        }

        log.warn("[Scheduler Contrats 48h] {} contrat(s) arrivant à échéance sous 48h (du {} au {}) :",
                contrats.size(), debut, limite);

        for (Contrat contrat : contrats) {
            Reservation reservation = contrat.getReservation();
            Client client = reservation != null ? reservation.getClient() : null;
            Vehicule vehicule = reservation != null ? reservation.getVehicule() : null;

            String clientInfo = client != null
                    ? client.getNom() + " " + client.getPrenom() + " (" + client.getEmail() + ")"
                    : "Client non renseigné";
            String vehiculeInfo = vehicule != null ? vehicule.getImmatriculation() : "Véhicule non renseigné";
            LocalDate dateFin = reservation != null ? reservation.getDateFin() : null;

            log.warn(" -> Contrat #{} | Échéance: {} | Réservation #{} | Client: {} | Véhicule: {} | Montant: {}",
                    contrat.getIdContrat(),
                    dateFin,
                    reservation != null ? reservation.getIdReservation() : null,
                    clientInfo,
                    vehiculeInfo,
                    contrat.getMontantTotal());
        }

        return contrats.stream()
                .map(contratMapper::toDto)
                .toList();
    }
}
