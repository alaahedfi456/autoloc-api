package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.EquipementDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeDTO create(VehiculeDTO vehiculeDTO) {
        if (vehiculeDTO.getIdVehicule() != null) {
            throw new IllegalArgumentException("Un nouveau véhicule ne doit pas avoir d'identifiant");
        }
        validerVehicule(vehiculeDTO);
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        rattacherAgenceEtEquipements(vehiculeDTO, vehicule);
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    @Override
    public VehiculeDTO findById(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    public VehiculeDTO update(Long id, VehiculeDTO vehiculeDTO) {
        validerVehicule(vehiculeDTO);
        Vehicule existant = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
        vehiculeMapper.updateEntity(vehiculeDTO, existant);
        rattacherAgenceEtEquipements(vehiculeDTO, existant);
        Vehicule saved = vehiculeRepository.save(existant);
        return vehiculeMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        if (idVehicule == null) {
            throw new IllegalArgumentException("L'identifiant du véhicule est obligatoire");
        }
        if (idEquipement == null) {
            throw new IllegalArgumentException("L'identifiant de l'équipement est obligatoire");
        }

        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        boolean dejaAffecte = vehicule.getEquipements().stream()
                .anyMatch(eq -> idEquipement.equals(eq.getIdEquipement()));
        if (!dejaAffecte) {
            vehicule.getEquipements().add(equipement);
        }

        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    private void validerVehicule(VehiculeDTO vehiculeDTO) {
        if (vehiculeDTO.getTarifJournalier() != null && vehiculeDTO.getTarifJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le tarif journalier du véhicule ne peut pas être négatif");
        }
    }

    private void rattacherAgenceEtEquipements(VehiculeDTO dto, Vehicule entity) {
        Long idAgence = dto.getIdAgence();
        if (idAgence != null) {
            Agence agence = agenceRepository.findById(idAgence)
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
            entity.setAgence(agence);
        } else if (dto.getAgence() == null) {
            entity.setAgence(null);
        }

        if (dto.getEquipements() != null) {
            List<Equipement> equipements = new ArrayList<>();
            for (EquipementDTO eqDto : dto.getEquipements()) {
                if (eqDto.getIdEquipement() != null) {
                    Equipement eq = equipementRepository.findById(eqDto.getIdEquipement())
                            .orElseThrow(() -> new ResourceNotFoundException("Equipement", eqDto.getIdEquipement()));
                    equipements.add(eq);
                }
            }
            entity.setEquipements(equipements);
        }
    }
}
