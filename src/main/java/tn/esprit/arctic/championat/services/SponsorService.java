package tn.esprit.arctic.championat.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import tn.esprit.arctic.championat.entities.Sponsor;
import tn.esprit.arctic.championat.repositories.ContratRepository;
import tn.esprit.arctic.championat.repositories.SponsorRepository;

import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Service
@Slf4j
public class SponsorService implements ISponsorService{
    SponsorRepository sp;
    @Override
    public Sponsor ajouterSponsor(Sponsor sponsor) {
        sponsor.setDateCreation(LocalDate.now());
        sponsor.setArchived(false);
        sponsor.setBloquerContrat(false);
        return sp.save(sponsor);
    }

    @Override
    public List<Sponsor> ajouterSponsors(List<Sponsor> sponsors) {
        sponsors.forEach(s -> {
            s.setDateCreation(LocalDate.now());
            s.setArchived(false);
            s.setBloquerContrat(false);
        });
        return sp.saveAll(sponsors);
    }

    @Override
    public Sponsor modifierSponsor(Sponsor sponsor) {
        sponsor.setDateDerniereModification(LocalDate.now());
        return sp.save(sponsor);
    }

    @Override
    public void supprimerSponsor(Long idSponsor) {
        sp.deleteById(idSponsor);
    }

    @Override
    public List<Sponsor> listSponsors() {
        return sp.findAll();
    }

    @Override
    public Sponsor recupererSponsor(Long idSponsor) {
        return sp.findById(idSponsor).orElse(null);
    }

    @Override
    public Boolean archiverSponsor(Long idSponsor) {
        Sponsor s = sp.findById(idSponsor).orElse(null);
        s.setArchived(Boolean.TRUE);
        sp.save(s);
        return s.getArchived();
    }
    private SponsorRepository sponsorRepository;


    private ContratRepository contratRepository;
    public Float pourcentageBudgetAnnuelConsomme(Long idSponsor) {
        int anneeActuelle = LocalDate.now().getYear();

        Sponsor sponsor = sponsorRepository.findById(idSponsor).orElse(null);

        if (sponsor == null) return 0f;

        // Récupérer la somme des montants des contrats du sponsor pour l'année en cours
        Float totalContrats = contratRepository
                .sumMontantBySponsorAndAnnee(sponsor, String.valueOf(anneeActuelle));

        if (totalContrats == null) totalContrats = 0f;

        // Calcul du pourcentage
        return (totalContrats / sponsor.getBudgetAnnuel()) * 100;
    }

    @Scheduled(cron = "0 0 9 * * MON")
    public void afficherPourcentageBudgetSponsors() {
        List<Sponsor> sponsors = sponsorRepository.findAll();

        for (Sponsor s : sponsors) {
            Float pourcentage = pourcentageBudgetAnnuelConsomme(s.getIdSponsor());
            log.info("sponsor: " + s.getNom() + " pourcentage : " + pourcentage);

            if (pourcentage >= 100) {
                log.info("budget dépassé!! vous ne pouvez plus faire de contrats");
                s.setBloquerContrat(true);
                sponsorRepository.save(s);
            } else if (pourcentage > 70) {
                log.info("attention budget presque consommé : " + pourcentage + " % !");
            }
        }
    }
}