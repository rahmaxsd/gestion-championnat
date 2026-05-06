package tn.esprit.arctic.championat.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.arctic.championat.entities.Contrat;
import tn.esprit.arctic.championat.entities.Equipe;
import tn.esprit.arctic.championat.entities.Sponsor;

import java.util.List;

public interface ContratRepository extends JpaRepository<Contrat,Long> {
    @Query("SELECT SUM(c.montant) FROM Contrat c " +
            "WHERE c.sponsor = :sponsor " +
            "AND c.annee = :annee " +
            "AND c.archived = false")
    Float sumMontantBySponsorAndAnnee(
            @Param("sponsor") Sponsor sponsor,
            @Param("annee") String annee
    );
    List<Contrat> findByAnneeLessThan(String annee);
    List<Contrat> findByArchivedFalseAndEquipe(Equipe equipe);
}
