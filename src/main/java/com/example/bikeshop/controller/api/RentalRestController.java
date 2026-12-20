package com.example.bikeshop.controller.api;

import com.example.bikeshop.dto.RentalRequest;
import com.example.bikeshop.model.Rental;
import com.example.bikeshop.model.RentalStatus;
import com.example.bikeshop.service.RentalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalRestController {

    private final RentalService rentalService;

    public RentalRestController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public List<Rental> getAll() {
        return rentalService.findAll();
    }

    @GetMapping("/{id}")
    public Rental getById(@PathVariable long id) {
        return rentalService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Rental> create(@RequestBody RentalRequest request) {
        Rental rental = rentalService.create(request.name(), request.email(), request.hours(), request.bikeIds());
        return ResponseEntity.created(URI.create("/api/rentals/" + rental.getId())).body(rental);
    }

    @PutMapping("/{id}/status")
    public Rental updateStatus(@PathVariable long id, @RequestParam RentalStatus status) {
        return rentalService.updateStatus(id, status);
    }
}
