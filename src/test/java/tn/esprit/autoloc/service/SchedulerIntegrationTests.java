package tn.esprit.autoloc.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class SchedulerIntegrationTests {

    @Autowired
    private ContratSchedulerService contratSchedulerService;

    @Autowired
    private VehiculeSchedulerService vehiculeSchedulerService;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IContratRepository contratRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Test
    @DisplayName("ContratSchedulerService identifie uniquement les contrats valides et actifs expirant sous 48h")
    void testIdentifierContratsArrivantAEcheance_MysqlIntegration() {
        LocalDate ref = LocalDate.of(2029, 5, 10);
        String suffix = UUID.randomUUID().toString().substring(0, 6);

        Client client = new Client();
        client.setNom("Test" + suffix);
        client.setPrenom("Scheduler");
        client.setEmail("sched." + suffix + "@test.tn");
        client.setDateInscription(LocalDate.now());
        client = clientRepository.save(client);

        Vehicule vehicule = creerVehicule("SCH-" + suffix, StatutVehicule.LOUE);

        Contrat cAujourdhui = creerContratAvecReservation(ref, ref, StatutReservation.CONFIRMEE, true, client, vehicule);
        Contrat cDans48h = creerContratAvecReservation(ref.minusDays(2), ref.plusDays(2), StatutReservation.CONFIRMEE, true, client, vehicule);
        Contrat cHorsDelai = creerContratAvecReservation(ref, ref.plusDays(3), StatutReservation.CONFIRMEE, true, client, vehicule);
        Contrat cDejaExpire = creerContratAvecReservation(ref.minusDays(4), ref.minusDays(1), StatutReservation.CONFIRMEE, true, client, vehicule);
        Contrat cTerminee = creerContratAvecReservation(ref, ref.plusDays(1), StatutReservation.TERMINEE, true, client, vehicule);
        Contrat cInvalide = creerContratAvecReservation(ref, ref.plusDays(1), StatutReservation.CONFIRMEE, false, client, vehicule);

        List<ContratDTO> detectes = contratSchedulerService.identifierContratsArrivantAEcheance(ref);
        List<Long> idsDetectes = detectes.stream().map(ContratDTO::getIdContrat).toList();

        assertThat(idsDetectes).contains(cAujourdhui.getIdContrat(), cDans48h.getIdContrat());
        assertThat(idsDetectes).doesNotContain(
                cHorsDelai.getIdContrat(),
                cDejaExpire.getIdContrat(),
                cTerminee.getIdContrat(),
                cInvalide.getIdContrat());
    }

    @Test
    @DisplayName("VehiculeSchedulerService clôture les locations échues (TERMINEE) et remet les véhicules à DISPONIBLE")
    void testCloturerLocationsTerminees_MysqlIntegration() {
        LocalDate aujourdhui = LocalDate.now();
        String suffix = UUID.randomUUID().toString().substring(0, 6);

        Vehicule vehiculeEchu = creerVehicule("FIN-" + suffix, StatutVehicule.LOUE);
        Reservation resEchue = creerReservation(aujourdhui.minusDays(3), aujourdhui.minusDays(1),
                StatutReservation.CONFIRMEE, vehiculeEchu);

        Vehicule vehiculeEnCours = creerVehicule("ACT-" + suffix, StatutVehicule.LOUE);
        Reservation resEnCours = creerReservation(aujourdhui.minusDays(1), aujourdhui,
                StatutReservation.CONFIRMEE, vehiculeEnCours);

        Vehicule vehiculeMaintenance = creerVehicule("MNT-" + suffix, StatutVehicule.MAINTENANCE);
        Reservation resMaintenance = creerReservation(aujourdhui.minusDays(4), aujourdhui.minusDays(1),
                StatutReservation.CONFIRMEE, vehiculeMaintenance);

        vehiculeSchedulerService.cloturerLocationsTerminees();

        Reservation resEchueMaj = reservationRepository.findById(resEchue.getIdReservation()).orElseThrow();
        Vehicule vehiculeEchuMaj = vehiculeRepository.findById(vehiculeEchu.getIdVehicule()).orElseThrow();
        assertThat(resEchueMaj.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(vehiculeEchuMaj.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);

        Reservation resEnCoursMaj = reservationRepository.findById(resEnCours.getIdReservation()).orElseThrow();
        Vehicule vehiculeEnCoursMaj = vehiculeRepository.findById(vehiculeEnCours.getIdVehicule()).orElseThrow();
        assertThat(resEnCoursMaj.getStatut()).isEqualTo(StatutReservation.CONFIRMEE);
        assertThat(vehiculeEnCoursMaj.getStatut()).isEqualTo(StatutVehicule.LOUE);

        Reservation resMaintenanceMaj = reservationRepository.findById(resMaintenance.getIdReservation()).orElseThrow();
        Vehicule vehiculeMaintenanceMaj = vehiculeRepository.findById(vehiculeMaintenance.getIdVehicule()).orElseThrow();
        assertThat(resMaintenanceMaj.getStatut()).isEqualTo(StatutReservation.TERMINEE);
        assertThat(vehiculeMaintenanceMaj.getStatut()).isEqualTo(StatutVehicule.MAINTENANCE);
    }

    private Vehicule creerVehicule(String immatriculation, StatutVehicule statut) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immatriculation);
        v.setMarque("Toyota");
        v.setModele("Corolla");
        v.setCategorie(CategorieVehicule.BERLINE);
        v.setTarifJournalier(new BigDecimal("110.00"));
        v.setStatut(statut);
        return vehiculeRepository.save(v);
    }

    private Reservation creerReservation(LocalDate debut, LocalDate fin, StatutReservation statut, Vehicule vehicule) {
        Reservation r = new Reservation();
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setStatut(statut);
        r.setVehicule(vehicule);
        return reservationRepository.save(r);
    }

    private Contrat creerContratAvecReservation(
            LocalDate debut,
            LocalDate fin,
            StatutReservation statut,
            boolean valide,
            Client client,
            Vehicule vehicule) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(debut);
        contrat.setMontantTotal(new BigDecimal("300.00"));
        contrat.setValide(valide);
        contrat = contratRepository.save(contrat);

        Reservation reservation = new Reservation();
        reservation.setDateDebut(debut);
        reservation.setDateFin(fin);
        reservation.setStatut(statut);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setContrat(contrat);
        contrat.setReservation(reservation);
        reservationRepository.save(reservation);

        return contrat;
    }
}
