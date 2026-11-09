package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.dto.EmployeDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.EmployeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    public EmployeDTO create(EmployeDTO employeDTO) {
        if (employeDTO.getIdEmploye() != null) {
            throw new IllegalArgumentException("Un nouvel employé ne doit pas avoir d'identifiant");
        }
        validerEmploye(employeDTO);
        Employe employe = employeMapper.toEntity(employeDTO);
        rattacherAgence(employeDTO, employe);
        Employe saved = employeRepository.save(employe);
        return employeMapper.toDto(saved);
    }

    @Override
    public EmployeDTO findById(Long id) {
        Employe employe = employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
        return employeMapper.toDto(employe);
    }

    @Override
    public List<EmployeDTO> findAll() {
        return employeRepository.findAll().stream()
                .map(employeMapper::toDto)
                .toList();
    }

    @Override
    public EmployeDTO update(Long id, EmployeDTO employeDTO) {
        validerEmploye(employeDTO);
        Employe existant = employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
        employeMapper.updateEntity(employeDTO, existant);
        rattacherAgence(employeDTO, existant);
        Employe saved = employeRepository.save(existant);
        return employeMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
    }

    private void validerEmploye(EmployeDTO employeDTO) {
        if (employeDTO.getNom() == null || employeDTO.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'employé est obligatoire");
        }
        if (employeDTO.getRole() == null) {
            throw new IllegalArgumentException("Le rôle/poste de l'employé est obligatoire");
        }
    }

    private void rattacherAgence(EmployeDTO dto, Employe entity) {
        Long idAgence = dto.getIdAgence();
        if (idAgence != null) {
            Agence agence = agenceRepository.findById(idAgence)
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
            entity.setAgence(agence);
        } else if (dto.getAgence() == null) {
            entity.setAgence(null);
        }
    }
}
