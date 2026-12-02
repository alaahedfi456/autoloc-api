package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    List<Contrat> findByDateSignatureAndReservationIsNull(LocalDate dateSignature);

    List<Contrat> findByDateSignature(LocalDate dateSignature);
}