package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.dto.EmployeDTO;

@Component
@RequiredArgsConstructor
public class EmployeMapper {

    private final AgenceMapper agenceMapper;

    public EmployeDTO toDto(Employe entity) {
        if (entity == null) {
            return null;
        }
        EmployeDTO dto = new EmployeDTO();
        dto.setIdEmploye(entity.getIdEmploye());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setRole(entity.getRole());
        dto.setAgence(agenceMapper.toDto(entity.getAgence()));
        return dto;
    }

    public Employe toEntity(EmployeDTO dto) {
        if (dto == null) {
            return null;
        }
        Employe entity = new Employe();
        entity.setIdEmploye(dto.getIdEmploye());
        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setRole(dto.getRole());
        if (dto.getAgence() != null) {
            entity.setAgence(agenceMapper.toEntity(dto.getAgence()));
        }
        return entity;
    }

    public void updateEntity(EmployeDTO dto, Employe entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setRole(dto.getRole());
    }
}
