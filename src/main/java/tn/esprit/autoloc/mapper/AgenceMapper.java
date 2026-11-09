package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.AgenceDTO;

@Component
public class AgenceMapper {

    public AgenceDTO toDto(Agence entity) {
        if (entity == null) {
            return null;
        }
        return new AgenceDTO(
                entity.getIdAgence(),
                entity.getNom(),
                entity.getVille(),
                entity.getAdresse(),
                entity.getTelephone()
        );
    }

    public Agence toEntity(AgenceDTO dto) {
        if (dto == null) {
            return null;
        }
        Agence entity = new Agence();
        entity.setIdAgence(dto.getIdAgence());
        entity.setNom(dto.getNom());
        entity.setVille(dto.getVille());
        entity.setAdresse(dto.getAdresse());
        entity.setTelephone(dto.getTelephone());
        return entity;
    }

    public void updateEntity(AgenceDTO dto, Agence entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setNom(dto.getNom());
        entity.setVille(dto.getVille());
        entity.setAdresse(dto.getAdresse());
        entity.setTelephone(dto.getTelephone());
    }
}
