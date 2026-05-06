package tn.esprit.arctic.championat.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.arctic.championat.entities.Pilote;

import java.util.List;

public interface PiloteRepository extends JpaRepository<Pilote,Long> {
    List<Pilote> findAllByOrderByNbPointsTotalDesc();
}
