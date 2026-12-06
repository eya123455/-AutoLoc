package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceRevenueDto;

import java.math.BigDecimal;
import java.util.List;

public interface AgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
            BigDecimal montantTotal);

    @Query("""
            select new tn.esprit.autoloc.web.dto.AgenceRevenueDto(
                a.idAgence, a.nom, sum(c.montantTotal))
            from Agence a
            left join a.vehicules v
            left join v.reservations r
            left join r.contrat c
            group by a.idAgence, a.nom
            order by a.idAgence
            """)
    List<AgenceRevenueDto> findRevenueByAgency();
}
