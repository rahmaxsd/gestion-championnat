package tn.esprit.arctic.championat.services;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.arctic.championat.entities.Pilote;
import tn.esprit.arctic.championat.repositories.PiloteRepository;
import tn.esprit.arctic.championat.repositories.PositionRepository;

import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Service
public class PiloteService implements IPiloteService{
    PiloteRepository pr;
    public String addPilote(Pilote p) {
        pr.save(p);
        return "Pilote ajouté avec succes";
    }


    private PiloteRepository piloteRepository;

    private PositionRepository positionRepository;
    @Scheduled(cron = "0 15 11 31 12 *")
    public void mettreAJourPointsEtClassementPilotes() {
        int anneeActuelle = LocalDate.now().getYear();
        List<Pilote> pilotes = piloteRepository.findAll();

        // Etape 1 : mettre à jour les points de chaque pilote
        for (Pilote p : pilotes) {
            Integer totalPoints = positionRepository
                    .sumPointsByPiloteAndAnnee(p, anneeActuelle);
            p.setNbPointsTotal(totalPoints != null ? totalPoints : 0);
            piloteRepository.save(p);
        }

        // Etape 2 : trier et attribuer le classement
        List<Pilote> pilotesTries = piloteRepository
                .findAllByOrderByNbPointsTotalDesc();

        int classement = 1;
        for (Pilote p : pilotesTries) {
            p.setClassementGeneral(classement++);
            piloteRepository.save(p);
        }
    }
}
