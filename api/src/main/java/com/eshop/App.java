package com.eshop;

import com.eshop.config.DatabaseConfig;
import com.eshop.controllers.ProductController;
import com.eshop.routes.AppRoutes;
import com.zaxxer.hikari.HikariDataSource;

import io.javalin.Javalin;

public class App {
    public static void main(String[] args) {
        HikariDataSource ds = DatabaseConfig.createDataSource();
        Runtime.getRuntime().addShutdownHook(new Thread(ds::close));

        ProductController productController = new ProductController(ds);

        var app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> it.anyHost());
            });
        }).start(8080);

        AppRoutes.register(app, productController);
    }
}
