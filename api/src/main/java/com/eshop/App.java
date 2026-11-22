package com.eshop;

import com.eshop.config.DatabaseConfig;
import com.eshop.controllers.AuthController;
import com.eshop.controllers.CategoryController;
import com.eshop.controllers.OrderController;
import com.eshop.controllers.ProductController;
import com.eshop.repositories.CategoryRepository;
import com.eshop.repositories.OrderRepository;
import com.eshop.repositories.ProductRepository;
import com.eshop.repositories.UserRepository;
import com.eshop.routes.AppRoutes;
import com.eshop.security.JwtService;
import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;

public class App {
    public static void main(String[] args) {
        HikariDataSource ds = DatabaseConfig.createDataSource();
        Runtime.getRuntime().addShutdownHook(new Thread(ds::close));

        ProductRepository productRepository = new ProductRepository(ds);
        CategoryRepository categoryRepository = new CategoryRepository(ds);
        UserRepository userRepository = new UserRepository(ds);
        OrderRepository orderRepository = new OrderRepository(ds);

        JwtService jwtService = new JwtService();

        ProductController productController = new ProductController(productRepository);
        CategoryController categoryController = new CategoryController(categoryRepository);
        AuthController authController = new AuthController(userRepository, jwtService);
        OrderController orderController = new OrderController(orderRepository);

        var app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> it.anyHost());
            });
        }).start(8080);

        AppRoutes.register(
            app,
            productController,
            categoryController,
            authController,
            orderController,
            jwtService
        );
    }
}