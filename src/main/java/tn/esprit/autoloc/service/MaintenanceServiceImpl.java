package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.MaintenanceDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.MaintenanceMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final MaintenanceMapper maintenanceMapper;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public MaintenanceDTO create(MaintenanceDTO maintenanceDTO) {
        if (maintenanceDTO.getIdMaintenance() != null) {
            throw new IllegalArgumentException("Une nouvelle maintenance ne doit pas avoir d'identifiant");
        }
        validerMaintenance(maintenanceDTO);
        Maintenance maintenance = maintenanceMapper.toEntity(maintenanceDTO);
        rattacherVehicule(maintenanceDTO, maintenance);
        Maintenance saved = maintenanceRepository.save(maintenance);
        return maintenanceMapper.toDto(saved);
    }

    @Override
    public MaintenanceDTO findById(Long id) {
        Maintenance maintenance = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
        return maintenanceMapper.toDto(maintenance);
    }

    @Override
    public List<MaintenanceDTO> findAll() {
        return maintenanceRepository.findAll().stream()
                .map(maintenanceMapper::toDto)
                .toList();
    }

    @Override
    public MaintenanceDTO update(Long id, MaintenanceDTO maintenanceDTO) {
        validerMaintenance(maintenanceDTO);
        Maintenance existant = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
        maintenanceMapper.updateEntity(maintenanceDTO, existant);
        rattacherVehicule(maintenanceDTO, existant);
        Maintenance saved = maintenanceRepository.save(existant);
        return maintenanceMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance", id);
        }
        maintenanceRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description de la maintenance est obligatoire");
        }
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new IllegalArgumentException("L'immatriculation du véhicule est obligatoire");
        }

        String desc = description.trim();
        String immat = immatriculation.trim();

        Vehicule vehicule = vehiculeRepository.findByImmatriculationIgnoreCase(immat)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicule introuvable avec l'immatriculation '" + immat + "'"));

        List<Maintenance> maintenances = maintenanceRepository.findByDescriptionIgnoreCaseAndVehiculeIsNull(desc);
        if (maintenances.isEmpty()) {
            maintenances = maintenanceRepository.findByDescriptionIgnoreCase(desc);
        }
        if (maintenances.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Maintenance introuvable avec la description '" + desc + "'");
        }

        Maintenance maintenance = maintenances.get(0);
        maintenance.setVehicule(vehicule);
        vehicule.setStatut(StatutVehicule.MAINTENANCE);

        Vehicule savedVehicule = vehiculeRepository.save(vehicule);
        maintenanceRepository.save(maintenance);
        return vehiculeMapper.toDto(savedVehicule);
    }

    private void validerMaintenance(MaintenanceDTO maintenanceDTO) {
        if (maintenanceDTO.getDateDebut() != null && maintenanceDTO.getDateFin() != null
                && maintenanceDTO.getDateFin().isBefore(maintenanceDTO.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
    }

    private void rattacherVehicule(MaintenanceDTO dto, Maintenance entity) {
        Long idVehicule = dto.getIdVehicule();
        if (idVehicule != null) {
            Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
            entity.setVehicule(vehicule);
        } else if (dto.getVehicule() == null) {
            entity.setVehicule(null);
        }
    }
}
