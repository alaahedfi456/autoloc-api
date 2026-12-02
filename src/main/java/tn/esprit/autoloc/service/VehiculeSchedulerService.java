package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void cloturerLocationsTerminees() {
        cloturerLocationsTerminees(LocalDate.now());
    }

    @Transactional
    public int cloturerLocationsTerminees(LocalDate dateReference) {
        LocalDate reference = dateReference != null ? dateReference : LocalDate.now();
        List<Reservation> locationsTerminees =
                reservationRepository.findLocationsTerminees(StatutReservation.CONFIRMEE, reference);

        if (locationsTerminees.isEmpty()) {
            log.info("[Scheduler Véhicules] Aucune location terminée à clôturer avant le {}.", reference);
            return 0;
        }

        for (Reservation reservation : locationsTerminees) {
            reservation.setStatut(StatutReservation.TERMINEE);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null) {
                boolean autreLocationActive = reservationRepository
                        .existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndIdReservationNot(
                                vehicule.getIdVehicule(),
                                StatutReservation.CONFIRMEE,
                                reference,
                                reference,
                                reservation.getIdReservation());

                if (!autreLocationActive && vehicule.getStatut() != StatutVehicule.MAINTENANCE) {
                    vehicule.setStatut(StatutVehicule.DISPONIBLE);
                    vehiculeRepository.save(vehicule);
                    log.info("[Scheduler Véhicules] Location #{} clôturée (TERMINEE) -> Véhicule {} ({}) remis à DISPONIBLE.",
                            reservation.getIdReservation(),
                            vehicule.getIdVehicule(),
                            vehicule.getImmatriculation());
                } else {
                    log.info("[Scheduler Véhicules] Location #{} clôturée (TERMINEE) -> Statut du véhicule {} conservé ({}).",
                            reservation.getIdReservation(),
                            vehicule.getIdVehicule(),
                            vehicule.getStatut());
                }
            } else {
                log.info("[Scheduler Véhicules] Location #{} clôturée (TERMINEE) (aucun véhicule associé).",
                        reservation.getIdReservation());
            }

            reservationRepository.save(reservation);
        }

        log.info("[Scheduler Véhicules] {} location(s) clôturée(s) avec succès.", locationsTerminees.size());
        return locationsTerminees.size();
    }
}
