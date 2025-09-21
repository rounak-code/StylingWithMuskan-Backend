package com.ecom.mobile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecom.model.Category;
import com.ecom.model.Product;
import com.ecom.service.CategoryService;
import com.ecom.service.ProductService;

import java.util.List;

@RestController
public class ProductController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @GetMapping("/mobileproducts")
    public ResponseEntity<?> getProducts(@RequestParam(value = "category", defaultValue = "") String category) {
        // Get all active categories and products for the given category
        List<Category> categories = categoryService.getAllActiveCategory();
        List<Product> products = productService.getAllActiveProducts(category);

        // Create a response object to return the data
        ProductsResponse response = new ProductsResponse(categories, products, category);

        return ResponseEntity.ok(response);
    }

    // Response DTO to structure the response
    public static class ProductsResponse {
        private List<Category> categories;
        private List<Product> products;
        private String paramValue;

        public ProductsResponse(List<Category> categories, List<Product> products, String paramValue) {
            this.categories = categories;
            this.products = products;
            this.paramValue = paramValue;
        }

        public List<Category> getCategories() {
            return categories;
        }

        public void setCategories(List<Category> categories) {
            this.categories = categories;
        }

        public List<Product> getProducts() {
            return products;
        }

        public void setProducts(List<Product> products) {
            this.products = products;
        }

        public String getParamValue() {
            return paramValue;
        }

        public void setParamValue(String paramValue) {
            this.paramValue = paramValue;
        }
    }
}
