package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Startup and Root Route Controller for Wardrobe Muse.
 * Ensures unauthenticated startup visits to /, /index, /home open the Login page.
 */
@Controller
public class AppRouteController {

    @GetMapping({"/", "/index", "/home", "/default"})
    public String handleStartupRoute() {
        return "redirect:/login.html";
    }
}
