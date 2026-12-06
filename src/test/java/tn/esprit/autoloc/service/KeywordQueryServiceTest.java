package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.MaintenanceRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.AgenceRevenueDto;
import tn.esprit.autoloc.web.dto.ClientReservationCountDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.ArgumentCaptor;

class KeywordQueryServiceTest {

    @Test
    void retrievesContractsByClientNameAndMapsResponses() {
        Client client = new Client(7L, "Martin", "Ada", "ada@example.com", null,
                "PERMIS-7", LocalDate.of(2026, 1, 1));
        Reservation reservation = new Reservation(3L, LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 4), StatutReservation.CONFIRMEE, client, null, null);
        Contrat contrat = new Contrat(11L, LocalDate.of(2026, 6, 1),
                BigDecimal.valueOf(300), true, reservation);
        ContratRepository contrats = mock(ContratRepository.class);
        when(contrats.findAllByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
                "Martin", "Ada")).thenReturn(List.of(contrat));

        var responses = new ContratServiceImpl(contrats, mock(ReservationRepository.class))
                .retrieveContratsByClientName("Martin", "Ada");

        assertEquals(1, responses.size());
        assertEquals(11L, responses.get(0).idContrat());
        verify(contrats).findAllByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
                "Martin", "Ada");
    }

    @Test
    void retrievesReservationsForClientAndVehicleWithinDateRange() {
        LocalDate dateDebut = LocalDate.of(2026, 7, 1);
        LocalDate dateFin = LocalDate.of(2026, 7, 31);
        Reservation reservation = new Reservation(5L, dateDebut, dateFin,
                StatutReservation.CONFIRMEE, null, null, null);
        ReservationRepository reservations = mock(ReservationRepository.class);
        when(reservations
                .findAllByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        7L, 4L, dateDebut, dateFin))
                .thenReturn(List.of(reservation));

        var responses = new ReservationServiceImpl(
                reservations,
                mock(ClientRepository.class),
                mock(ContratRepository.class),
                mock(VehiculeRepository.class))
                .retrieveReservationsByClientAndVehiculeBetweenDates(7L, 4L, dateDebut, dateFin);

        assertEquals(1, responses.size());
        assertEquals(5L, responses.get(0).idReservation());
        verify(reservations)
                .findAllByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        7L, 4L, dateDebut, dateFin);
    }

    @Test
    void retrievesAgenciesWithAtLeastOneContractAboveAmount() {
        Agence agence = new Agence(2L, "Centre", "Tunis", null, null, new LinkedHashSet<>());
        AgenceRepository agences = mock(AgenceRepository.class);
        when(agences.findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
                BigDecimal.valueOf(500))).thenReturn(List.of(agence));

        var responses = new AgenceServiceImpl(agences)
                .retrieveAgencesWithContractsAbove(BigDecimal.valueOf(500));

        assertEquals(1, responses.size());
        assertEquals(2L, responses.get(0).idAgence());
        verify(agences).findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
                BigDecimal.valueOf(500));
    }

    @Test
    void assignsVehicleToAgencyForContractSearch() {
        Agence agence = new Agence(2L, "Centre", "Tunis", null, null, new LinkedHashSet<>());
        Vehicule vehicule = new Vehicule(4L, "AA-123-BB", "Renault", "Clio",
                CategorieVehicule.CITADINE, BigDecimal.valueOf(50), StatutVehicule.DISPONIBLE,
                new LinkedHashSet<>(), new LinkedHashSet<>(), null, new LinkedHashSet<>());
        VehiculeRepository vehicules = mock(VehiculeRepository.class);
        AgenceRepository agences = mock(AgenceRepository.class);
        when(vehicules.findById(4L)).thenReturn(Optional.of(vehicule));
        when(agences.findById(2L)).thenReturn(Optional.of(agence));
        when(vehicules.save(vehicule)).thenReturn(vehicule);

        var response = new VehiculeServiceImpl(
                vehicules,
                mock(EquipementRepository.class),
                mock(MaintenanceRepository.class),
                agences).affecterVehiculeAAgence(4L, 2L);

        assertEquals(2L, vehicule.getAgence().getIdAgence());
        assertEquals(2L, response.idAgence());
    }

    @Test
    void retrievesAvailableVehiclesForCityCategoryAndPeriod() {
        LocalDate dateDebut = LocalDate.of(2026, 8, 1);
        LocalDate dateFin = LocalDate.of(2026, 8, 10);
        Vehicule vehicule = new Vehicule(4L, "AA-123-BB", "Renault", "Clio",
                CategorieVehicule.CITADINE, BigDecimal.valueOf(50), StatutVehicule.DISPONIBLE,
                new LinkedHashSet<>(), new LinkedHashSet<>(), null, new LinkedHashSet<>());
        VehiculeRepository vehicules = mock(VehiculeRepository.class);
        when(vehicules.findAvailableInCityAndCategoryForPeriod(
                "Tunis", CategorieVehicule.CITADINE, dateDebut, dateFin, StatutReservation.CONFIRMEE))
                .thenReturn(List.of(vehicule));

        var responses = new VehiculeServiceImpl(
                vehicules,
                mock(EquipementRepository.class),
                mock(MaintenanceRepository.class),
                mock(AgenceRepository.class))
                .retrieveAvailableVehicules(" Tunis ", CategorieVehicule.CITADINE, dateDebut, dateFin);

        assertEquals(1, responses.size());
        assertEquals(4L, responses.get(0).idVehicule());
        verify(vehicules).findAvailableInCityAndCategoryForPeriod(
                "Tunis", CategorieVehicule.CITADINE, dateDebut, dateFin, StatutReservation.CONFIRMEE);
    }

    @Test
    void rejectsInvalidAvailableVehiclePeriod() {
        VehiculeServiceImpl service = new VehiculeServiceImpl(
                mock(VehiculeRepository.class),
                mock(EquipementRepository.class),
                mock(MaintenanceRepository.class),
                mock(AgenceRepository.class));

        assertThrows(InvalidRequestException.class, () -> service.retrieveAvailableVehicules(
                "Tunis",
                CategorieVehicule.CITADINE,
                LocalDate.of(2026, 8, 10),
                LocalDate.of(2026, 8, 1)));
    }

    @Test
    void returnsAgencyRevenueProjectionIncludingZeroWhenNoContracts() {
        AgenceRepository agences = mock(AgenceRepository.class);
        when(agences.findRevenueByAgency()).thenReturn(List.of(
                new AgenceRevenueDto(1L, "Centre", BigDecimal.valueOf(1250)),
                new AgenceRevenueDto(2L, "Nord", null)));

        var results = new AgenceServiceImpl(agences).retrieveRevenueByAgency();

        assertEquals(BigDecimal.valueOf(1250), results.get(0).chiffreAffaires());
        assertEquals(BigDecimal.ZERO, results.get(1).chiffreAffaires());
        verify(agences).findRevenueByAgency();
    }

    @Test
    void returnsTopFiveClientsByReservationCount() {
        ClientRepository clients = mock(ClientRepository.class);
        List<ClientReservationCountDto> expected = List.of(
                new ClientReservationCountDto(1L, "Martin", "Ada", 12L));
        when(clients.findTopClientsByReservationCount(PageRequest.of(0, 5))).thenReturn(expected);

        var results = new ClientServiceImpl(clients).retrieveTopClientsByReservationCount();

        assertEquals(expected, results);
        verify(clients).findTopClientsByReservationCount(PageRequest.of(0, 5));
    }

    @Test
    void computesEndOfDayExpiryWindowFromHourLimit() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 6, 10, 0);

        assertEquals(LocalDate.of(2026, 12, 6),
                ContratServiceImpl.latestEndOfDayWithinHours(now, 14));
        assertEquals(LocalDate.of(2026, 12, 7),
                ContratServiceImpl.latestEndOfDayWithinHours(now, 48));
    }

    @Test
    void queriesValidContractsWithinTheRequestedExpiryWindow() {
        ContratRepository contrats = mock(ContratRepository.class);
        when(contrats.findValidContractsExpiringBetween(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());
        ContratServiceImpl service = new ContratServiceImpl(
                contrats, mock(ReservationRepository.class));

        service.retrieveValidContractsExpiringWithinHours(48);

        ArgumentCaptor<LocalDate> dates = ArgumentCaptor.forClass(LocalDate.class);
        verify(contrats).findValidContractsExpiringBetween(dates.capture(), dates.capture());
        assertTrue(!dates.getAllValues().get(1).isBefore(dates.getAllValues().get(0)));
        assertTrue(dates.getAllValues().get(1).isBefore(LocalDate.now().plusDays(2)));
    }
}
