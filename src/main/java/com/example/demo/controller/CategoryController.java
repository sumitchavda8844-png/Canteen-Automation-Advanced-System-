package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.entity.Category;
import com.example.demo.service.CategoryService;

@org.springframework.stereotype.Controller
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryService categoryservice;

    public CategoryController(CategoryService categoryservice) {
        this.categoryservice = categoryservice;
    }

    @GetMapping("/Category")
    public String getAllCategory(Model model) {
        List<Category> allCategory = categoryservice.getAllCategoryList();
        model.addAttribute("categories", allCategory);
        return "category";
    }

    @PostMapping("/ADMIN/Category/create")
    public String createCategory(Category category) {
        categoryservice.createCategory(category);
        return "create_category";
    }

    @GetMapping("/create-category")
    public String getCreateCategory() {
        return "create_category";
    }

    @PutMapping("/ADMIN/Category/edit/{categoryid}")
    public ResponseEntity<Category> postMappingUpdate(@PathVariable Long categoryid, @RequestBody Category category) {
        Category updatecat = categoryservice.updateCategory(categoryid, category);
        return ResponseEntity.ok(updatecat);
    }

    @RequestMapping("/ADMIN/Category/remove/{id}")
    public ResponseEntity<Void> deleteMappingCategory(@PathVariable Long id) {
        boolean isDeleted = categoryservice.deleteCategory(id);

        if (isDeleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}
