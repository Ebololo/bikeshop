package com.example.bikeshop.controller.web;

import com.example.bikeshop.exception.BikeShopException;
import com.example.bikeshop.model.RentalStatus;
import com.example.bikeshop.service.CustomerService;
import com.example.bikeshop.service.RentalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminRentalController {

    private final RentalService rentalService;
    private final CustomerService customerService;

    public AdminRentalController(RentalService rentalService, CustomerService customerService) {
        this.rentalService = rentalService;
        this.customerService = customerService;
    }

    @GetMapping("/rentals")
    public String rentals(Model model) {
        model.addAttribute("rentals", rentalService.findAll());
        model.addAttribute("statuses", RentalStatus.values());
        return "admin/rentals";
    }

    @PostMapping("/rentals/{id}/status")
    public String changeStatus(@PathVariable long id, @RequestParam RentalStatus status,
                               RedirectAttributes redirect) {
        try {
            rentalService.updateStatus(id, status);
            redirect.addFlashAttribute("message", "Rental #" + id + " is now " + status);
        } catch (BikeShopException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/rentals";
    }

    @GetMapping("/customers")
    public String customers(Model model) {
        model.addAttribute("customers", customerService.findAllWithRentals());
        return "admin/customers";
    }
}
