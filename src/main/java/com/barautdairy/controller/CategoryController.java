package com.barautdairy.controller;

import com.barautdairy.dto.CategoryDTO;
import com.barautdairy.service.CategoryService;
import com.barautdairy.util.ResponseHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<Object> getAllCategories() {
        List<CategoryDTO> categories = categoryService.getAllCategories();
        return ResponseHandler.generateResponse("Categories fetched successfully", HttpStatus.OK, categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getCategoryById(@PathVariable Long id) {
        CategoryDTO category = categoryService.getCategoryById(id);
        return ResponseHandler.generateResponse("Category fetched successfully", HttpStatus.OK, category);
    }

    @PostMapping
    public ResponseEntity<Object> addCategory(@RequestBody CategoryDTO categoryDTO) {
        CategoryDTO saved = categoryService.saveCategory(categoryDTO);
        return ResponseHandler.generateResponse("Category added successfully", HttpStatus.CREATED, saved);
    }
}
