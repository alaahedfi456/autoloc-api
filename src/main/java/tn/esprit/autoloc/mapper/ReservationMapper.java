package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ReservationDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;

@Component
@RequiredArgsConstructor
public class ReservationMapper {

    private final ClientMapper clientMapper;
    private final VehiculeMapper vehiculeMapper;
    private final ContratMapper contratMapper;

    public ReservationDTO toDto(Reservation entity) {
        if (entity == null) {
            return null;
        }
        ReservationDTO dto = new ReservationDTO();
        dto.setIdReservation(entity.getIdReservation());
        dto.setDateDebut(entity.getDateDebut());
        dto.setDateFin(entity.getDateFin());
        dto.setStatut(entity.getStatut());
        dto.setClient(clientMapper.toDto(entity.getClient()));
        dto.setVehicule(vehiculeMapper.toDto(entity.getVehicule()));
        dto.setContrat(contratMapper.toDto(entity.getContrat()));
        return dto;
    }

    public ReservationResponseDTO toResponseDto(Reservation entity) {
        if (entity == null) {
            return null;
        }
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setIdReservation(entity.getIdReservation());
        dto.setDateDebut(entity.getDateDebut());
        dto.setDateFin(entity.getDateFin());
        dto.setStatut(entity.getStatut());
        dto.setClient(clientMapper.toDto(entity.getClient()));
        dto.setVehicule(vehiculeMapper.toDto(entity.getVehicule()));
        dto.setContrat(contratMapper.toDto(entity.getContrat()));
        return dto;
    }

    public Reservation toEntity(ReservationDTO dto) {
        if (dto == null) {
            return null;
        }
        Reservation entity = new Reservation();
        entity.setIdReservation(dto.getIdReservation());
        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());
        entity.setStatut(dto.getStatut());
        if (dto.getClient() != null) {
            entity.setClient(clientMapper.toEntity(dto.getClient()));
        }
        if (dto.getVehicule() != null) {
            entity.setVehicule(vehiculeMapper.toEntity(dto.getVehicule()));
        }
        if (dto.getContrat() != null) {
            entity.setContrat(contratMapper.toEntity(dto.getContrat()));
        }
        return entity;
    }

    public void updateEntity(ReservationDTO dto, Reservation entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());
        entity.setStatut(dto.getStatut());
    }
}
