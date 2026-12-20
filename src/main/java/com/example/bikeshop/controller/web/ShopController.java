package com.example.bikeshop.controller.web;

import com.example.bikeshop.config.Cart;
import com.example.bikeshop.exception.BikeShopException;
import com.example.bikeshop.exception.ResourceNotFoundException;
import com.example.bikeshop.model.Bike;
import com.example.bikeshop.model.BikeType;
import com.example.bikeshop.model.Rental;
import com.example.bikeshop.service.BikeService;
import com.example.bikeshop.service.RentalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/** Customer flow: browse catalog -> cart -> checkout -> my rentals. */
@Controller
public class ShopController {

    private final BikeService bikeService;
    private final RentalService rentalService;
    private final Cart cart;

    public ShopController(BikeService bikeService, RentalService rentalService, Cart cart) {
        this.bikeService = bikeService;
        this.rentalService = rentalService;
        this.cart = cart;
    }

    @GetMapping("/")
    public String catalog(@RequestParam(required = false) BikeType type, Model model) {
        model.addAttribute("bikes", bikeService.findAll(type));
        model.addAttribute("types", BikeType.values());
        model.addAttribute("selectedType", type);
        return "catalog";
    }

    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable long id, RedirectAttributes redirect) {
        try {
            Bike bike = rentalService.requireAvailable(id);
            cart.add(id);
            redirect.addFlashAttribute("message", bike.getBrand() + " added to your cart");
        } catch (BikeShopException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/cart")
    public String showCart(Model model) {
        List<Bike> bikes = new ArrayList<>();
        for (Long id : cart.getBikeIds()) {
            try {
                bikes.add(bikeService.getById(id));
            } catch (ResourceNotFoundException e) {
                cart.remove(id);            // bike was deleted by an admin meanwhile
            }
        }
        model.addAttribute("bikes", bikes);
        model.addAttribute("hourlyTotal", bikes.stream().mapToDouble(Bike::getHourlyRate).sum());
        model.addAttribute("depositTotal", bikes.stream().mapToDouble(Bike::getDeposit).sum());
        model.addAttribute("maxHours", RentalService.MAX_HOURS);
        return "cart";
    }

    @PostMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable long id) {
        cart.remove(id);
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkout(@RequestParam String name, @RequestParam String email,
                           @RequestParam int hours, RedirectAttributes redirect) {
        try {
            Rental rental = rentalService.create(name, email, hours, cart.getBikeIds());
            cart.clear();
            redirect.addFlashAttribute("message", "Rental #" + rental.getId()
                    + " created. We will confirm it shortly.");
            redirect.addAttribute("email", rental.getCustomer().getEmail());
            return "redirect:/rentals";
        } catch (BikeShopException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/rentals")
    public String myRentals(@RequestParam(required = false) String email, Model model) {
        model.addAttribute("email", email);
        if (email != null && !email.isBlank()) {
            model.addAttribute("rentals", rentalService.findByEmail(email));
        }
        return "my-rentals";
    }
}
