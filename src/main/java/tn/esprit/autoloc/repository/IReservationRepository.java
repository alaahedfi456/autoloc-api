package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByDateDebutAndDateFinAndContratIsNull(LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    @Query("SELECT r FROM Reservation r LEFT JOIN FETCH r.vehicule " +
            "WHERE r.statut = :statut AND r.dateFin < :dateReference")
    List<Reservation> findLocationsTerminees(
            @Param("statut") StatutReservation statut,
            @Param("dateReference") LocalDate dateReference);

    boolean existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqualAndIdReservationNot(
            Long idVehicule,
            StatutReservation statut,
            LocalDate dateDebut,
            LocalDate dateFin,
            Long idReservation);
}