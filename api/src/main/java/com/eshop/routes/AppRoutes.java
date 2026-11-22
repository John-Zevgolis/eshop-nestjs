package com.eshop.routes;

import com.eshop.controllers.AuthController;
import com.eshop.controllers.CategoryController;
import com.eshop.controllers.OrderController;
import com.eshop.controllers.ProductController;
import com.eshop.security.JwtService;
import io.javalin.Javalin;
import io.javalin.http.HandlerType;
import java.util.Map;

public final class AppRoutes {
    private AppRoutes() {}

    public static void register(
        Javalin app,
        ProductController productController,
        CategoryController categoryController,
        AuthController authController,
        OrderController orderController,
        JwtService jwtService
    ) {
        app.get("/api/products", productController::getAll);
        app.get("/api/products/{id}", productController::getById);

        app.get("/api/categories", categoryController::getAll);
        app.get("/api/categories/{id}", categoryController::getById);

        app.post("/api/auth/signup", authController::signup);
        app.post("/api/auth/login", authController::login);

        app.before("/api/orders", ctx -> {
            if (ctx.method() == HandlerType.OPTIONS) {
                return;
            }

            String authHeader = ctx.header("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                ctx.status(401).json(Map.of(
                    "status", "error",
                    "message", "Missing or invalid Authorization header."
                ));
                return;
            }

            String token = authHeader.substring(7).trim();
            JwtService.JwtUser authUser = jwtService.verifyToken(token).orElse(null);
            if (authUser == null) {
                ctx.status(401).json(Map.of(
                    "status", "error",
                    "message", "Token is invalid or expired."
                ));
                return;
            }

            ctx.attribute("authUser", authUser);
        });

        app.post("/api/orders", orderController::create);
    }
}