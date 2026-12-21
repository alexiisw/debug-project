package nl.pluralsight.stagepass.service;

import nl.pluralsight.stagepass.model.Booking;
import nl.pluralsight.stagepass.model.Concert;
import nl.pluralsight.stagepass.model.ConcertSummary;
import nl.pluralsight.stagepass.repository.BookingRepository;
import nl.pluralsight.stagepass.repository.ConcertRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ConcertService {

    private final ConcertRepository concertRepository;
    private final BookingRepository bookingRepository;

    public ConcertService(ConcertRepository concertRepository, BookingRepository bookingRepository) {
        this.concertRepository = concertRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Concert> getAllConcerts() {
        return concertRepository.findAll();
    }

    // FEAT 03: see only future concerts, not ones that already happened
    public List<Concert> getUpcomingConcerts(){
        return concertRepository.findByDateAfterOrderByDateAsc(LocalDate.now());
    }

    public Optional<Concert> getConcertById(Long id) {
        return concertRepository.findById(id);
    }

    // FEAT 02: see only concerts by a specific artist
    public List<Concert> getConcertsByArtistId(Long artistId) {
        return concertRepository.findByArtistId(artistId);
    }

    // FEAT 04: create a concert summary
    public ConcertSummary getConcertSummary(Long id) {

        //Find the concert
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Concert not found!"));
        //searches for the concert(by id), orElseThrow() checks whether the concert exists;
        // new ResponseStatusException(...) explicitly tells Spring to return HTTP 404
        // while () -> new RuntimeException(...) tells Java what exception to create if the concert isn't found.

        //Find all the bookings associated with this concert
        List<Booking> bookings = bookingRepository.findByConcertId(id);//contain all bookings associated with that id

        // Calculates seats booked
        int seatsBooked = 0; // creates a running total

        for (int i = 0; i < bookings.size(); i++) { //
            seatsBooked += bookings.get(i).getNumberOfTickets(); // bookings.get(i) retrieves one Booking object from your list.
            // .getNumberOfTickets() retrieves the ticket count; += adds that number to your running total.
        }

        // Calculates total for seats booked
        BigDecimal totalPrice = BigDecimal.ZERO; // creates a running total

        for (int i = 0; i < bookings.size(); i++) {
            totalPrice = totalPrice.add(bookings.get(i).getTotalPrice()); // .getTotalPrice() retrieves the item price; += adds that number to your running total.
        }
        return new ConcertSummary(
                concert.getId(),
                concert.getTitle(),
                concert.getTotalSeats(),
                seatsBooked,
                concert.getAvailableSeats(),
                totalPrice);
    }

    public Concert createConcert(Concert concert) {
        return concertRepository.save(concert);
    }

    public Optional<Concert> updateConcert(Long id, Concert updatedConcert) {
        return concertRepository.findById(id).map(existing -> {
            existing.setTitle(updatedConcert.getTitle());
            existing.setDate(updatedConcert.getDate());
            existing.setArtist(updatedConcert.getArtist());
            existing.setVenue(updatedConcert.getVenue());
            existing.setTotalSeats(updatedConcert.getTotalSeats());
            existing.setAvailableSeats(updatedConcert.getAvailableSeats());
            existing.setTicketPrice(updatedConcert.getTicketPrice());
            return concertRepository.save(existing);
        });
    }

    public boolean deleteConcert(Long id) {
        if (concertRepository.existsById(id)) {
            concertRepository.deleteById(id);
            return true;
        }
        return false;
    }


}
