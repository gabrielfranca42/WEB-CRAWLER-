package com.webcrawler.api.service;

import com.webcrawler.api.dto.ProductRequestDTO;
import com.webcrawler.api.dto.ProductResponseDTO;
import com.webcrawler.api.exception.ResourceNotFoundException;
import com.webcrawler.api.model.Product;
import com.webcrawler.api.model.ProductUrl;
import com.webcrawler.api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        Product product = Product.builder()
                .name(request.getName())
                .targetPrice(request.getTargetPrice())
                .active(true)
                .build();

        if (request.getUrls() != null && !request.getUrls().isEmpty()) {
            List<ProductUrl> urls = request.getUrls().stream().map(urlReq ->
                    ProductUrl.builder()
                            .storeName(urlReq.getStoreName())
                            .url(urlReq.getUrl())
                            .product(product)
                            .build()
            ).collect(Collectors.toList());
            product.setUrls(urls);
        }

        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }

    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ProductResponseDTO getProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com id: " + id));
        return mapToResponse(product);
    }

    private ProductResponseDTO mapToResponse(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .targetPrice(product.getTargetPrice())
                .active(product.getActive())
                .urls(product.getUrls() == null ? List.of() : product.getUrls().stream()
                        .map(u -> ProductResponseDTO.ProductUrlResponseDTO.builder()
                                .id(u.getId())
                                .storeName(u.getStoreName())
                                .url(u.getUrl())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
