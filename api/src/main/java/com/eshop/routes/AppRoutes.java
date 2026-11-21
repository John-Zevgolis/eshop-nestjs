package com.eshop.routes;

import com.eshop.controllers.ProductController;
import io.javalin.Javalin;

public final class AppRoutes {

    private AppRoutes() {}

    public static void register(Javalin app, ProductController productController) {
        app.get("/api/products", productController::getAll);
    }
}