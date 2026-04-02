package com.example.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Category;
import com.example.demo.entity.MenuItem;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.service.MenuItemService;

@Controller
public class MenuItemController {

    private final MenuItemService menuitemservice;
    private final CategoryRepository categoryRepository;

    public MenuItemController(MenuItemService menuitemservice, CategoryRepository categoryRepository) {
        this.menuitemservice = menuitemservice;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/menuitem")
    public String getMappingMenu(Model model) {
        List<MenuItem> getAllMenuItems = menuitemservice.getAllMenuItems();
        model.addAttribute("menuitems", getAllMenuItems);
        return "menuitem";
    }

    @PostMapping("/menuitem/create")
    public MenuItem postMethodName(@RequestBody MenuItem menuitem) {
        return menuitemservice.addMenuItem(menuitem);
    }

    @GetMapping("/menuitem/create-page")
    public String getCreatePage() {
        return "create_item";
    }

    @PostMapping("/ADMIN/create-item")
    public String postCreateItems(MenuItem item, @RequestParam Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid category id: " + categoryId));

        item.setCategory(category);
        menuitemservice.addMenuItem(item);
        return "create_item";
    }

}
