package com.pazzar.service;

import com.pazzar.entities.Product;
import com.pazzar.entities.User;
import com.pazzar.repositories.ProductRepository;
import com.pazzar.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {
    ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductService(
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }
    public Product getProductById(Integer id){
        if (id!=null) {
            return productRepository.findById(id).orElseThrow(() -> new RuntimeException("product not found"));
        }
        else{
            throw new RuntimeException("Product id not found");
        }
    }
    public Product updateProduct(Integer id, Product product){
        if (id==null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Product existingProduct = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        User currentUser = getCurrentUser();

        if (!existingProduct.getOwner().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update someone else's product."
            );
        }
        existingProduct.setDescription(product.getDescription());
        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStock(product.getStock());
        return productRepository.save(existingProduct);
    }
    public Product createProduct(Product product) {
        User owner = getCurrentUser();

        product.setOwner(owner);

        return productRepository.save(product);
    }
    public void deleteProduct(Integer id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));

        User currentUser = getCurrentUser();

        if (!product.getOwner().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot delete someone else's product."
            );
        }

        productRepository.delete(product);
    }
    private User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }
}
