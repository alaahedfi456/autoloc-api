package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.dto.MaintenanceDTO;

@Component
@RequiredArgsConstructor
public class MaintenanceMapper {

    private final VehiculeMapper vehiculeMapper;

    public MaintenanceDTO toDto(Maintenance entity) {
        if (entity == null) {
            return null;
        }
        MaintenanceDTO dto = new MaintenanceDTO();
        dto.setIdMaintenance(entity.getIdMaintenance());
        dto.setDateDebut(entity.getDateDebut());
        dto.setDateFin(entity.getDateFin());
        dto.setDescription(entity.getDescription());
        dto.setVehicule(vehiculeMapper.toDto(entity.getVehicule()));
        return dto;
    }

    public Maintenance toEntity(MaintenanceDTO dto) {
        if (dto == null) {
            return null;
        }
        Maintenance entity = new Maintenance();
        entity.setIdMaintenance(dto.getIdMaintenance());
        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());
        entity.setDescription(dto.getDescription());
        if (dto.getVehicule() != null) {
            entity.setVehicule(vehiculeMapper.toEntity(dto.getVehicule()));
        }
        return entity;
    }

    public void updateEntity(MaintenanceDTO dto, Maintenance entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());
        entity.setDescription(dto.getDescription());
    }
}
