package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.dto.PaiementDTO;

@Component
public class PaiementMapper {

    public PaiementDTO toDto(Paiement entity) {
        if (entity == null) {
            return null;
        }
        PaiementDTO dto = new PaiementDTO();
        dto.setIdPaiement(entity.getIdPaiement());
        dto.setMontant(entity.getMontant());
        dto.setDatePaiement(entity.getDatePaiement());
        dto.setModePaiement(entity.getModePaiement());
        if (entity.getContrat() != null) {
            dto.setIdContrat(entity.getContrat().getIdContrat());
        }
        return dto;
    }

    public Paiement toEntity(PaiementDTO dto) {
        if (dto == null) {
            return null;
        }
        Paiement entity = new Paiement();
        entity.setIdPaiement(dto.getIdPaiement());
        entity.setMontant(dto.getMontant());
        entity.setDatePaiement(dto.getDatePaiement());
        entity.setModePaiement(dto.getModePaiement());
        return entity;
    }

    public void updateEntity(PaiementDTO dto, Paiement entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setMontant(dto.getMontant());
        entity.setDatePaiement(dto.getDatePaiement());
        entity.setModePaiement(dto.getModePaiement());
    }
}
