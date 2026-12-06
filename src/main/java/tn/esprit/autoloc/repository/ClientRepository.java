package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientReservationCountDto;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {
    List<Client> findAllByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    @Query("""
            select new tn.esprit.autoloc.web.dto.ClientReservationCountDto(
                c.idClient, c.nom, c.prenom, count(r.idReservation))
            from Reservation r
            join r.client c
            group by c.idClient, c.nom, c.prenom
            order by count(r.idReservation) desc, c.idClient asc
            """)
    List<ClientReservationCountDto> findTopClientsByReservationCount(Pageable pageable);
}
