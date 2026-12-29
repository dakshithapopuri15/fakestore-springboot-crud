package com.example.fakestore.service;

import com.example.fakestore.dto.*;
import com.example.fakestore.entity.Product;
import com.example.fakestore.entity.Rating;
import com.example.fakestore.exception.ProductNotFoundException;
import com.example.fakestore.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repository;
    private final RestClient restClient;

    public ProductService(ProductRepository repository, RestClient.Builder builder) {
        this.repository = repository;
        this.restClient = builder.baseUrl("https://fakestoreapi.com").build();
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(findProduct(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request);
        return toResponse(repository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findProduct(id);
        applyRequest(product, request);
        return toResponse(repository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = findProduct(id);
        repository.delete(product);
    }

    @Transactional
    public List<ProductResponse> importFakeStoreProducts() {
        FakeStoreProduct[] remoteProducts;
        try {
            remoteProducts = restClient.get()
                    .uri("/products")
                    .retrieve()
                    .body(FakeStoreProduct[].class);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Could not retrieve products from FakeStoreAPI", ex);
        }

        if (remoteProducts == null) {
            throw new IllegalStateException("FakeStoreAPI returned an empty response");
        }

        List<Product> products = Arrays.stream(remoteProducts)
                .map(this::fromExternal)
                .toList();

        return repository.saveAll(products).stream().map(this::toResponse).toList();
    }

    private Product findProduct(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private void applyRequest(Product product, ProductRequest request) {
        product.setTitle(request.title());
        product.setPrice(request.price());
        product.setDescription(request.description());
        product.setCategory(request.category());
        product.setImage(request.image());
        product.setRating(request.rating() == null ? null :
                new Rating(request.rating().rate(), request.rating().count()));
    }

    private Product fromExternal(FakeStoreProduct source) {
        Product product = new Product();
        product.setId(source.id());
        product.setTitle(source.title());
        product.setPrice(source.price());
        product.setDescription(source.description());
        product.setCategory(source.category());
        product.setImage(source.image());
        if (source.rating() != null) {
            product.setRating(new Rating(source.rating().rate(), source.rating().count()));
        }
        return product;
    }

    private ProductResponse toResponse(Product product) {
        ProductResponse.RatingResponse rating = product.getRating() == null ? null :
                new ProductResponse.RatingResponse(
                        product.getRating().getRate(), product.getRating().getCount());
        return new ProductResponse(product.getId(), product.getTitle(), product.getPrice(),
                product.getDescription(), product.getCategory(), product.getImage(), rating);
    }
}
