package tn.esprit.arctic.championat.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.arctic.championat.entities.Contrat;
import tn.esprit.arctic.championat.entities.Equipe;
import tn.esprit.arctic.championat.repositories.ContratRepository;
import tn.esprit.arctic.championat.repositories.EquipeRepository;

import java.time.LocalDate;
import java.util.List;



@AllArgsConstructor
@Service

@Slf4j  // ← ça crée automatiquement le "log"
public class ContratService {

    @Autowired
    private ContratRepository contratRepository;  // ← injection

    @Autowired
    private EquipeRepository equipeRepository;    // ← injection

    @Scheduled(fixedRate = 30000)
    public void archiverContratsExpireesEtAffichageContratsActifsParEquipe() {
        int anneeActuelle = LocalDate.now().getYear();

        List<Contrat> contratsExpires = contratRepository
                .findByAnneeLessThan(String.valueOf(anneeActuelle));

        for (Contrat c : contratsExpires) {
            c.setArchived(true);
            contratRepository.save(c);
        }

        List<Equipe> equipes = equipeRepository.findAll();
        for (Equipe eq : equipes) {
            List<Contrat> contratsActifs = contratRepository
                    .findByArchivedFalseAndEquipe(eq);
            for (Contrat c : contratsActifs) {
                log.info("L'équipe " + eq.getLibelle() +
                        " a un contrat d'un montant de " +
                        c.getMontant() + " avec le sponsor " +
                        c.getSponsor().getNom());
            }
        }
    }
}
