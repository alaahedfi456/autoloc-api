package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;
    private final ContratMapper contratMapper;

    @Override
    public ReservationDTO create(ReservationDTO reservationDTO) {
        if (reservationDTO.getIdReservation() != null) {
            throw new IllegalArgumentException("Une nouvelle réservation ne doit pas avoir d'identifiant");
        }
        validerReservation(reservationDTO);
        Reservation reservation = reservationMapper.toEntity(reservationDTO);
        rattacherEntites(reservationDTO, reservation);
        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toDto(saved);
    }

    @Override
    public ReservationDTO findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return reservationMapper.toDto(reservation);
    }

    @Override
    public List<ReservationDTO> findAll() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    public ReservationDTO update(Long id, ReservationDTO reservationDTO) {
        validerReservation(reservationDTO);
        Reservation existant = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        reservationMapper.updateEntity(reservationDTO, existant);
        rattacherEntites(reservationDTO, existant);
        Reservation saved = reservationRepository.save(existant);
        return reservationMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        if (idReservation == null) {
            throw new IllegalArgumentException("L'identifiant de la réservation est obligatoire");
        }
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom du client sont obligatoires");
        }

        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", idReservation));

        String nomNettoye = nom.trim();
        String prenomNettoye = prenom.trim();
        List<Client> clients = clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase(nomNettoye, prenomNettoye);
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Client introuvable avec le nom '" + nomNettoye + "' et le prénom '" + prenomNettoye + "'");
        }
        if (clients.size() > 1) {
            throw new IllegalArgumentException(
                    "Plusieurs clients correspondent au nom '" + nomNettoye + "' et au prénom '" + prenomNettoye + "'");
        }

        reservation.setClient(clients.get(0));
        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Les données de la réservation et du contrat sont obligatoires");
        }
        validerDates(requestDTO.getDateDebut(), requestDTO.getDateFin());
        if (requestDTO.getDateSignature() == null) {
            throw new IllegalArgumentException("La date de signature du contrat est obligatoire");
        }
        if (requestDTO.getMontantTotal() == null) {
            throw new IllegalArgumentException("Le montant total du contrat est obligatoire");
        }
        if (requestDTO.getMontantTotal().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le montant total du contrat ne peut pas être négatif");
        }

        ContratDTO contratDTO = new ContratDTO();
        contratDTO.setDateSignature(requestDTO.getDateSignature());
        contratDTO.setMontantTotal(requestDTO.getMontantTotal());
        contratDTO.setValide(requestDTO.isValide());
        if (requestDTO.getPaiements() != null) {
            contratDTO.setPaiements(new ArrayList<>(requestDTO.getPaiements()));
        }
        Contrat contrat = contratMapper.toEntity(contratDTO);
        Contrat savedContrat = contratRepository.save(contrat);

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(requestDTO.getStatut() != null ? requestDTO.getStatut() : StatutReservation.EN_ATTENTE);
        reservation.setContrat(savedContrat);
        savedContrat.setReservation(reservation);

        if (requestDTO.getIdClient() != null) {
            Client client = clientRepository.findById(requestDTO.getIdClient())
                    .orElseThrow(() -> new ResourceNotFoundException("Client", requestDTO.getIdClient()));
            reservation.setClient(client);
        }
        if (requestDTO.getIdVehicule() != null) {
            Vehicule vehicule = vehiculeRepository.findById(requestDTO.getIdVehicule())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", requestDTO.getIdVehicule()));
            reservation.setVehicule(vehicule);
        }

        Reservation savedReservation = reservationRepository.save(reservation);
        return reservationMapper.toResponseDto(savedReservation);
    }

    private void validerReservation(ReservationDTO reservationDTO) {
        validerDates(reservationDTO.getDateDebut(), reservationDTO.getDateFin());
    }

    private void validerDates(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut != null && dateFin != null && dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
    }

    private void rattacherEntites(ReservationDTO dto, Reservation entity) {
        Long idClient = dto.getIdClient();
        if (idClient != null) {
            Client client = clientRepository.findById(idClient)
                    .orElseThrow(() -> new ResourceNotFoundException("Client", idClient));
            entity.setClient(client);
        } else if (dto.getClient() == null) {
            entity.setClient(null);
        }

        Long idVehicule = dto.getIdVehicule();
        if (idVehicule != null) {
            Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
            entity.setVehicule(vehicule);
        } else if (dto.getVehicule() == null) {
            entity.setVehicule(null);
        }

        Long idContrat = dto.getIdContrat();
        if (idContrat != null) {
            Contrat contrat = contratRepository.findById(idContrat)
                    .orElseThrow(() -> new ResourceNotFoundException("Contrat", idContrat));
            entity.setContrat(contrat);
        } else if (dto.getContrat() == null) {
            entity.setContrat(null);
        }
    }
}
