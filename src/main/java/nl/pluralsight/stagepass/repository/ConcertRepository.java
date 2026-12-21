package nl.pluralsight.stagepass.repository;

import nl.pluralsight.stagepass.model.Concert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ConcertRepository extends JpaRepository<Concert, Long> {
    //Feat 02
    List<Concert> findByArtistId(Long artistId); //Spring Data JPA generates the query for you based on the method name
    //Feat 03:
    List<Concert> findByDateAfterOrderByDateAsc(LocalDate date); //
}
