package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Maintenance;

import java.util.List;

public interface IMaintenanceRepository extends JpaRepository<Maintenance, Long> {
    List<Maintenance> findByDescriptionIgnoreCaseAndVehiculeIsNull(String description);

    List<Maintenance> findByDescriptionIgnoreCase(String description);
}