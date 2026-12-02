package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.ContratDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratService {
    ContratDTO create(ContratDTO contratDTO);
    ContratDTO findById(Long id);
    List<ContratDTO> findAll();
    ContratDTO update(Long id, ContratDTO contratDTO);
    void deleteById(Long id);

    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
}
