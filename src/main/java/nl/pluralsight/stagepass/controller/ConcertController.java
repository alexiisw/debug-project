package nl.pluralsight.stagepass.controller;

import jakarta.validation.Valid;
import nl.pluralsight.stagepass.model.Concert;
import nl.pluralsight.stagepass.model.ConcertSummary;
import nl.pluralsight.stagepass.service.BookingService;
import nl.pluralsight.stagepass.service.ConcertService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/concerts")
public class ConcertController {

    private final ConcertService concertService;
    private final BookingService bookingService;

    public ConcertController(ConcertService concertService, BookingService bookingService) {
        this.concertService = concertService;
        this.bookingService = bookingService;
    }

    @GetMapping
    public ResponseEntity<List<Concert>> getAllConcerts() {
        return ResponseEntity.ok(concertService.getAllConcerts());
    }

    @GetMapping ("/upcoming")
    public ResponseEntity<List<Concert>> getUpcomingConcerts(){
        return ResponseEntity.ok(concertService.getUpcomingConcerts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Concert> getConcertById(@PathVariable Long id) {
        return concertService.getConcertById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/artist/{artistId}")
    public ResponseEntity<List<Concert>> getConcertsByArtistId(@PathVariable Long artistId) {
        return ResponseEntity.ok(concertService.getConcertsByArtistId(artistId));
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<ConcertSummary> getConcertSummary(@PathVariable Long id){
        return ResponseEntity.ok(concertService.getConcertSummary(id));
    }

    @PostMapping
    public ResponseEntity<Concert> createConcert(@Valid @RequestBody Concert concert) {
        Concert created = concertService.createConcert(concert);
        return ResponseEntity.status(HttpStatus.CREATED).body(created); // Bug 1: fix HTTP status code from 200(OK) to 201(CREATED)
        // Builds the HTTP response; .status(...): Specifies the HTTP status code;
        // HttpStatus.CREATED: Spring's constant for 201; .body(created): Includes your saved booking in the response
    }

    @PutMapping("/{id}")
    public ResponseEntity<Concert> updateConcert(@PathVariable Long id, @RequestBody Concert concert) {
        return concertService.updateConcert(id, concert)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConcert(@PathVariable Long id) {
        if (concertService.deleteConcert(id)) {
            return ResponseEntity.noContent().build(); // returns 204 No Content ; build completes the response without a body
        }
        return ResponseEntity.notFound().build(); // returns 404 Not Found when the service reports that the booking doesn't exist
    }

}
