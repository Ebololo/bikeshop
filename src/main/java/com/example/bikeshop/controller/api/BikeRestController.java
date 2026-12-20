package com.example.bikeshop.controller.api;

import com.example.bikeshop.model.Bike;
import com.example.bikeshop.model.BikeType;
import com.example.bikeshop.service.BikeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/bikes")
public class BikeRestController {

    private final BikeService bikeService;

    public BikeRestController(BikeService bikeService) {
        this.bikeService = bikeService;
    }

    @GetMapping
    public List<Bike> getAll(@RequestParam(required = false) BikeType type) {
        return bikeService.findAll(type);
    }

    @GetMapping("/{id}")
    public Bike getById(@PathVariable long id) {
        return bikeService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Bike> create(@RequestBody Bike bike) {
        Bike saved = bikeService.create(bike);
        return ResponseEntity.created(URI.create("/api/bikes/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public Bike update(@PathVariable long id, @RequestBody Bike bike) {
        return bikeService.update(id, bike);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        bikeService.delete(id);
    }
}
