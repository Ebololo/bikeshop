package com.example.bikeshop.controller.web;

import com.example.bikeshop.config.Cart;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Values every page needs (cart badge in the navigation). */
@ControllerAdvice(basePackages = "com.example.bikeshop.controller.web")
public class GlobalModelAttributes {

    private final Cart cart;

    public GlobalModelAttributes(Cart cart) {
        this.cart = cart;
    }

    @ModelAttribute("cartCount")
    public int cartCount() {
        return cart.size();
    }
}
