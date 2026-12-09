package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping({"/", "/home"})
    public String homePage() {
        return "home";
    }

    @GetMapping("/admin/categories")
    public String categoriesPage() {
        return "categories";
    }

    @GetMapping("/admin/products")
    public String productsPage() {
        return "products";
    }
}
