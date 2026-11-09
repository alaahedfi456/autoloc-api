package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.PaiementDTO;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public ContratDTO toDto(Contrat entity) {
        if (entity == null) {
            return null;
        }
        ContratDTO dto = new ContratDTO();
        dto.setIdContrat(entity.getIdContrat());
        dto.setDateSignature(entity.getDateSignature());
        dto.setMontantTotal(entity.getMontantTotal());
        dto.setValide(entity.isValide());
        if (entity.getPaiements() != null) {
            List<PaiementDTO> paiementDTOs = entity.getPaiements().stream()
                    .map(paiementMapper::toDto)
                    .toList();
            dto.setPaiements(new ArrayList<>(paiementDTOs));
        }
        return dto;
    }

    public Contrat toEntity(ContratDTO dto) {
        if (dto == null) {
            return null;
        }
        Contrat entity = new Contrat();
        entity.setIdContrat(dto.getIdContrat());
        entity.setDateSignature(dto.getDateSignature());
        entity.setMontantTotal(dto.getMontantTotal());
        entity.setValide(dto.isValide());
        if (dto.getPaiements() != null) {
            List<Paiement> paiements = new ArrayList<>();
            for (PaiementDTO pDto : dto.getPaiements()) {
                Paiement paiement = paiementMapper.toEntity(pDto);
                if (paiement != null) {
                    paiement.setContrat(entity);
                    paiements.add(paiement);
                }
            }
            entity.setPaiements(paiements);
        }
        return entity;
    }

    public void updateEntity(ContratDTO dto, Contrat entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setDateSignature(dto.getDateSignature());
        entity.setMontantTotal(dto.getMontantTotal());
        entity.setValide(dto.isValide());
    }
}
