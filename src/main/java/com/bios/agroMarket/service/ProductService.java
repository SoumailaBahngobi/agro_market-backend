package com.bios.agroMarket.service;

import com.bios.agroMarket.entity.Product;
import com.bios.agroMarket.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> search(int page, int size, String category, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        String cat = StringUtils.hasText(category) ? category.toUpperCase() : null;
        String q   = StringUtils.hasText(search)   ? search : null;
        return productRepository.search(cat, q, pageable);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Produit introuvable : " + id));
    }

    public Product save(Product product) { return productRepository.save(product); }

    public Product update(Long id, Product updated) {
        Product p = getById(id);
        p.setName(updated.getName()); p.setDescription(updated.getDescription());
        p.setPrice(updated.getPrice()); p.setStock(updated.getStock());
        p.setUnit(updated.getUnit()); p.setCategory(updated.getCategory());
        p.setImageUrl(updated.getImageUrl()); p.setAvailable(updated.isAvailable());
        return productRepository.save(p);
    }

    public void delete(Long id) { productRepository.deleteById(id); }

    public Map<String, Object> getStats() {
        return Map.of("total", productRepository.count(),
            "available", productRepository.countByAvailableTrue(),
            "cereales",  productRepository.countByCategory("CEREALES"),
            "tubercules",productRepository.countByCategory("TUBERCULES"),
            "legumes",   productRepository.countByCategory("LEGUMES"),
            "fruits",    productRepository.countByCategory("FRUITS"));
    }
}
