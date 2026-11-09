package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.dto.EquipementDTO;

@Component
public class EquipementMapper {

    public EquipementDTO toDto(Equipement entity) {
        if (entity == null) {
            return null;
        }
        return new EquipementDTO(
                entity.getIdEquipement(),
                entity.getLibelle()
        );
    }

    public Equipement toEntity(EquipementDTO dto) {
        if (dto == null) {
            return null;
        }
        Equipement entity = new Equipement();
        entity.setIdEquipement(dto.getIdEquipement());
        entity.setLibelle(dto.getLibelle());
        return entity;
    }

    public void updateEntity(EquipementDTO dto, Equipement entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setLibelle(dto.getLibelle());
    }
}
