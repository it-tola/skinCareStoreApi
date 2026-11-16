package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.CategoryRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ProductRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Category;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.CategorySalesReport;
import com.tola.rupp.kh.store.SkinCareStore.service.CategoryReportService;
import com.tola.rupp.kh.store.SkinCareStore.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryReportServiceImpl implements CategoryReportService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategorySalesReport> getCategoryPercentage() {
        List<Category> allCategories = categoryRepository.findAll();
        List<Product> allProducts = productRepository.findAll(ProductSpecification.hastcategory());
        long grandTotal = allProducts.size();

        // Count products grouped by category name
        Map<String, Long> productCountByCategory = allProducts.stream()
                .filter(p -> p.getCategory() != null && p.getCategory().getName() != null)
                .collect(Collectors.groupingBy(p -> p.getCategory().getName(), Collectors.counting()));

        // Ensure ALL categories are included, even those with 0 products (0% percentage)
        Map<String, Long> completeCategoryCounts = new LinkedHashMap<>();
        for (Category category : allCategories) {
            if (category.getName() != null && !category.getName().isBlank()) {
                completeCategoryCounts.put(category.getName(), productCountByCategory.getOrDefault(category.getName(), 0L));
            }
        }

        // Also include any category from products in case it wasn't in allCategories
        productCountByCategory.forEach(completeCategoryCounts::putIfAbsent);

        return completeCategoryCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(e -> {
                    long count = e.getValue();
                    double percentage = grandTotal > 0
                            ? BigDecimal.valueOf(count * 100.0 / grandTotal)
                                    .setScale(2, RoundingMode.HALF_UP)
                                    .doubleValue()
                            : 0.0;
                    return new CategorySalesReport(e.getKey(), count, percentage);
                })
                .toList();
    }
}
