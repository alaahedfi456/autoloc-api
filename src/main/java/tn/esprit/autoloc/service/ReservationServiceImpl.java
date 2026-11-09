package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ReservationDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;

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

    private void validerReservation(ReservationDTO reservationDTO) {
        if (reservationDTO.getDateDebut() != null && reservationDTO.getDateFin() != null
                && reservationDTO.getDateFin().isBefore(reservationDTO.getDateDebut())) {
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
