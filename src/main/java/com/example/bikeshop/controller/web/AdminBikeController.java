package com.example.bikeshop.controller.web;

import com.example.bikeshop.exception.BikeShopException;
import com.example.bikeshop.model.Bike;
import com.example.bikeshop.model.BikeType;
import com.example.bikeshop.service.BikeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/bikes")
public class AdminBikeController {

    private final BikeService bikeService;

    public AdminBikeController(BikeService bikeService) {
        this.bikeService = bikeService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("bikes", bikeService.findAll(null));
        return "admin/bikes";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("bike", new Bike());
        model.addAttribute("types", BikeType.values());
        return "admin/bike-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("bike", bikeService.getById(id));
            model.addAttribute("types", BikeType.values());
            return "admin/bike-form";
        } catch (BikeShopException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/bikes";
        }
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("bike") Bike bike, Model model, RedirectAttributes redirect) {
        try {
            if (bike.getId() == null) {
                bikeService.create(bike);
                redirect.addFlashAttribute("message", "Bike " + bike.getBrand() + " created");
            } else {
                bikeService.update(bike.getId(), bike);
                redirect.addFlashAttribute("message", "Bike " + bike.getBrand() + " updated");
            }
            return "redirect:/admin/bikes";
        } catch (BikeShopException e) {
            model.addAttribute("error", e.getMessage());      // stay on the form, keep the input
            model.addAttribute("types", BikeType.values());
            return "admin/bike-form";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        try {
            bikeService.delete(id);
            redirect.addFlashAttribute("message", "Bike deleted");
        } catch (BikeShopException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bikes";
    }
}
