package com.poly.controller.admin;

import com.poly.dao.CategoryDAO;
import com.poly.dao.ProductDAO;
import com.poly.entity.Product;
import com.poly.entity.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    @Autowired ProductDAO productDAO;
    @Autowired CategoryDAO categoryDAO;

    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", productDAO.findAll());
        return "admin/product/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryDAO.findAll());
        return "admin/product/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        Product p = productDAO.findById(id).orElse(new Product());
        model.addAttribute("product", p);
        model.addAttribute("categories", categoryDAO.findAll());
        return "admin/product/form";
    }

    @GetMapping("/save")
    public String redirectIfGet() {
        return "redirect:/admin/products";
    }

    // --- ĐÃ SỬA: Thêm Quantity (Tồn kho) vào đây ---
    @PostMapping("/save")
    public String saveProduct(
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("image") String image,
            @RequestParam(value = "available", defaultValue = "false") Boolean available,
            @RequestParam(value = "quantity", defaultValue = "0") Integer quantity, // THÊM DÒNG NÀY
            @RequestParam("category.id") String categoryId) {
        
        Product product;

        if (id != null) {
            product = productDAO.findById(id).orElse(new Product());
        } else {
            product = new Product();
            product.setCreateDate(new Date()); 
        }

        product.setName(name);
        product.setPrice(price);
        product.setAvailable(available);
        product.setQuantity(quantity); // THÊM DÒNG NÀY: Lưu số lượng tồn kho

        // Nếu available = false nhưng nhập quantity > 0 thì tự động bật available lên true (Logic thông minh)
        if(quantity > 0) {
            product.setAvailable(true);
        } else {
            product.setAvailable(false);
        }

        if (image != null && !image.isEmpty()) {
            product.setImage(image);
        }

        Category cat = categoryDAO.findById(categoryId).orElse(null);
        product.setCategory(cat);

        productDAO.save(product);
        
        return "redirect:/admin/products";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable("id") Integer id) {
        productDAO.deleteById(id);
        return "redirect:/admin/products";
    }
}