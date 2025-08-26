package com.security.spring_security.controller;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/pro")
public class ProductController {

    public record Product(int productId, String productName, double price){}

    public List<Product> products = new ArrayList<>(
            List.of(new Product(1,"soap",10),
                    new Product(2,"clothes",4000),
                    new Product(3,"chocolate",900),
                    new Product(4,"milk",500),
                    new Product(5,"engine",6000),
                    new Product(6,"oil",9000),
                    new Product(7,"frankie",200),
                    new Product(8,"motor",80000),
                    new Product(9,"phone",9100)
            )
    );

    @GetMapping("get")
    public List<Product> getProducts(){
        return products;
    }

    @PostMapping("add")
    public Product addProduct(@RequestBody Product product){
        products.add(product);
        return product;
    }
}


