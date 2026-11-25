package com.eshop.controllers;

import com.eshop.repositories.CategoryRepository;
import io.javalin.http.Context;
import java.util.Map;
import org.jdbi.v3.core.JdbiException;

public class CategoryController {
    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void getAll(Context ctx) {
        try {
            ctx.json(categoryRepository.findAll());
        } catch (JdbiException e) {
            e.printStackTrace();
            ctx.status(500).json(Map.of("error", "Database error while fetching categories"));
        }
    }

    public void getById(Context ctx) {
        int id;
        try {
            id = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Invalid category id"));
            return;
        }

        try {
            categoryRepository.findById(id)
                .ifPresentOrElse(
                    ctx::json,
                    () -> ctx.status(404).json(Map.of("error", "Category not found"))
                );
        } catch (JdbiException e) {
            e.printStackTrace();
            ctx.status(500).json(Map.of("error", "Database error while fetching category"));
        }
    }
}