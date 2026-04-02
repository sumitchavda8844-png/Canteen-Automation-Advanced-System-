package com.example.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.entity.MenuItem;
import com.example.demo.repository.MenuItemRepository;

@Controller
@CrossOrigin(origins = "*")
public class PageController {

    private final MenuItemRepository menurepo;

    public PageController(MenuItemRepository menurepo) {
        this.menurepo = menurepo;
    }

    @GetMapping("/HomePage")
    public String getHomePage(Model model) {

        List<MenuItem> allItems = menurepo.findTop9By();

        model.addAttribute("massage", "Welcome to home page!");
        model.addAttribute("items", allItems);
        return "home";
    }

}
