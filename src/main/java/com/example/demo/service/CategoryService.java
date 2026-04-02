package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Category;
import com.example.demo.exception.CategoryNotfoundException;
import com.example.demo.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryrepo;

    public CategoryService(CategoryRepository categoryrepo) {
        this.categoryrepo = categoryrepo;
    }

    public List<Category> getAllCategoryList() {
        return categoryrepo.findAll();
    }

    public Category createCategory(Category category) {
        return categoryrepo.save(category);
    }

    public Category updateCategory(Long Id, Category category) {
        Optional<Category> optionalcat = categoryrepo.findById(Id);

        if (optionalcat.isPresent()) {
            Category exictingcat = optionalcat.get();

            category.setName(exictingcat.getName());
            category.setDescription(exictingcat.getDescription());
            category.setCategoryImageUrl(exictingcat.getCategoryImageUrl());

            return categoryrepo.save(exictingcat);
        } else {
            throw new CategoryNotfoundException("Such A Category Not Exists" + Id);
        }

    }

    public boolean deleteCategory(Long id) {
        if (categoryrepo.findById(id).isPresent()) {
            categoryrepo.deleteById(id);
            return true;
        } else {
            throw new CategoryNotfoundException("Such A Category Not Exists OR Already It Has Been Deleted" + id);
        }

    }

}
