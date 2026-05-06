package tn.esprit.arctic.championat.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.arctic.championat.entities.Pilote;
import tn.esprit.arctic.championat.entities.Position;

public interface PositionRepository extends JpaRepository<Position,Long> {
    @Query("SELECT SUM(pos.nbPoints) FROM Position pos " +
            "WHERE pos.pilote = :pilote " +
            "AND YEAR(pos.course.dateCourse) = :annee")
    Integer sumPointsByPiloteAndAnnee(
            @Param("pilote") Pilote pilote,
            @Param("annee") int annee
    );
}
