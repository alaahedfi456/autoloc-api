package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.EquipementDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class VehiculeMapper {

    private final AgenceMapper agenceMapper;
    private final EquipementMapper equipementMapper;

    public VehiculeDTO toDto(Vehicule entity) {
        if (entity == null) {
            return null;
        }
        VehiculeDTO dto = new VehiculeDTO();
        dto.setIdVehicule(entity.getIdVehicule());
        dto.setImmatriculation(entity.getImmatriculation());
        dto.setMarque(entity.getMarque());
        dto.setModele(entity.getModele());
        dto.setCategorie(entity.getCategorie());
        dto.setTarifJournalier(entity.getTarifJournalier());
        dto.setStatut(entity.getStatut());
        dto.setAgence(agenceMapper.toDto(entity.getAgence()));
        if (entity.getEquipements() != null) {
            List<EquipementDTO> eqDtos = entity.getEquipements().stream()
                    .map(equipementMapper::toDto)
                    .toList();
            dto.setEquipements(new ArrayList<>(eqDtos));
        }
        return dto;
    }

    public Vehicule toEntity(VehiculeDTO dto) {
        if (dto == null) {
            return null;
        }
        Vehicule entity = new Vehicule();
        entity.setIdVehicule(dto.getIdVehicule());
        entity.setImmatriculation(dto.getImmatriculation());
        entity.setMarque(dto.getMarque());
        entity.setModele(dto.getModele());
        entity.setCategorie(dto.getCategorie());
        entity.setTarifJournalier(dto.getTarifJournalier());
        entity.setStatut(dto.getStatut());
        if (dto.getAgence() != null) {
            entity.setAgence(agenceMapper.toEntity(dto.getAgence()));
        }
        if (dto.getEquipements() != null) {
            entity.setEquipements(new ArrayList<>(dto.getEquipements().stream()
                    .map(equipementMapper::toEntity)
                    .toList()));
        }
        return entity;
    }

    public void updateEntity(VehiculeDTO dto, Vehicule entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setImmatriculation(dto.getImmatriculation());
        entity.setMarque(dto.getMarque());
        entity.setModele(dto.getModele());
        entity.setCategorie(dto.getCategorie());
        entity.setTarifJournalier(dto.getTarifJournalier());
        entity.setStatut(dto.getStatut());
    }
}
