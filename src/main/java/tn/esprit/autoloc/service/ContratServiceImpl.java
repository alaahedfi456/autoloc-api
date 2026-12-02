package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public ContratDTO create(ContratDTO contratDTO) {
        if (contratDTO.getIdContrat() != null) {
            throw new IllegalArgumentException("Un nouveau contrat ne doit pas avoir d'identifiant");
        }
        validerContrat(contratDTO);
        Contrat contrat = contratMapper.toEntity(contratDTO);
        if (contrat.getPaiements() != null) {
            contrat.getPaiements().forEach(p -> p.setContrat(contrat));
        }
        Contrat saved = contratRepository.save(contrat);
        return contratMapper.toDto(saved);
    }

    @Override
    public ContratDTO findById(Long id) {
        Contrat contrat = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
        return contratMapper.toDto(contrat);
    }

    @Override
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream()
                .map(contratMapper::toDto)
                .toList();
    }

    @Override
    public ContratDTO update(Long id, ContratDTO contratDTO) {
        validerContrat(contratDTO);
        Contrat existant = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
        contratMapper.updateEntity(contratDTO, existant);
        Contrat saved = contratRepository.save(existant);
        return contratMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        contratRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de signature, de début et de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }

        List<Contrat> contrats = contratRepository.findByDateSignatureAndReservationIsNull(dateSignature);
        if (contrats.isEmpty()) {
            contrats = contratRepository.findByDateSignature(dateSignature);
        }
        if (contrats.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Contrat introuvable avec la date de signature " + dateSignature);
        }

        List<Reservation> reservations = reservationRepository.findByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin);
        if (reservations.isEmpty()) {
            reservations = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin);
        }
        if (reservations.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Réservation introuvable pour la période du " + dateDebut + " au " + dateFin);
        }

        Contrat contrat = contrats.get(0);
        Reservation reservation = reservations.get(0);

        if (reservation.getContrat() != null && reservation.getContrat().getIdContrat().equals(contrat.getIdContrat())) {
            return contratMapper.toDto(contrat);
        }
        if (contrat.getReservation() != null
                && !contrat.getReservation().getIdReservation().equals(reservation.getIdReservation())) {
            throw new IllegalArgumentException("Ce contrat est déjà associé à une autre réservation");
        }
        if (reservation.getContrat() != null
                && !reservation.getContrat().getIdContrat().equals(contrat.getIdContrat())) {
            throw new IllegalArgumentException("Cette réservation possède déjà un contrat associé");
        }

        reservation.setContrat(contrat);
        contrat.setReservation(reservation);
        reservationRepository.save(reservation);
        return contratMapper.toDto(contrat);
    }

    private void validerContrat(ContratDTO contratDTO) {
        if (contratDTO.getMontantTotal() != null && contratDTO.getMontantTotal().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le montant total du contrat ne peut pas être négatif");
        }
    }
}
