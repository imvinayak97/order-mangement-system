package com.vvg.product_service.service;

import com.vvg.product_service.dto.ProductRequest;
import com.vvg.product_service.dto.ProductResponse;
import com.vvg.product_service.entity.Product;
import com.vvg.product_service.exception.DuplicateProductSkuException;
import com.vvg.product_service.exception.ProductNotFoundException;
import com.vvg.product_service.repository.ProductRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class ProductService {
    private final ProductRepository productRepository;

    @Transactional
    public ProductResponse createProduct(ProductRequest request){
        String sku=normalizeSku(request.sku());
        if(productRepository.existsBySku(sku)){
            throw new DuplicateProductSkuException("Product with SKU "+sku+" already exists");
        }
        Product product=new Product();
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setSku(sku);
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        Product savedProduct=productRepository.save(product);
        return mapToResponse(savedProduct);
    }

    public List<ProductResponse> getAllProducts(){
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    public ProductResponse getProductById(Long id){
        Product product=productRepository.findById(id)
                .orElseThrow(()->new ProductNotFoundException("Product not found Id: "+id));
        return mapToResponse(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long id,ProductRequest request){
        Product product=productRepository.findById(id)
                .orElseThrow(()->new ProductNotFoundException("Product not found Id: "+id));
            String sku=normalizeSku(request.sku());
            if(productRepository.existsBySkuAndIdNot(sku,id)){
                throw new DuplicateProductSkuException("Product with SKU "+sku+" already exists");
            }
            product.setName(request.name().trim());
            product.setSku(request.sku());
            product.setDescription(request.description());
            product.setPrice(request.price());
            product.setStockQuantity(request.stockQuantity());

            Product updateProduct=productRepository.save(product);
            return mapToResponse(updateProduct);
    }

    @Transactional
    public void deleteProduct(Long id){
        Product product = productRepository.findById(id)
                .orElseThrow(()->
                        new ProductNotFoundException("Product not found with ID: "+id));
        productRepository.delete(product);

    }
    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(
            product.getId(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity()
        );
    }

    private String normalizeSku(@NotBlank(message = "SKU is required") @Size(max = 50,message = "SKU cannot exceed 50 characters") String sku) {
    return sku.trim().toLowerCase(Locale.ROOT);
    }
}
