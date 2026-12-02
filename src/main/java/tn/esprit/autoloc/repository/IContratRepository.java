package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    List<Contrat> findByDateSignatureAndReservationIsNull(LocalDate dateSignature);

    List<Contrat> findByDateSignature(LocalDate dateSignature);

    @Query("SELECT c FROM Contrat c JOIN FETCH c.reservation r " +
            "LEFT JOIN FETCH r.client " +
            "LEFT JOIN FETCH r.vehicule " +
            "WHERE c.valide = true " +
            "AND (r.statut IS NULL OR r.statut NOT IN :statutsClotures) " +
            "AND r.dateFin >= :dateDebut AND r.dateFin <= :dateLimite")
    List<Contrat> findContratsArrivantAEcheance(
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateLimite") LocalDate dateLimite,
            @Param("statutsClotures") List<StatutReservation> statutsClotures);
}