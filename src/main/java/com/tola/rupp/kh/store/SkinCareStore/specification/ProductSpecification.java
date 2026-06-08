package com.tola.rupp.kh.store.SkinCareStore.specification;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProductSpecification implements Specification<Product> {
    private ProductFitter productFitter;
    List<Predicate> predicates = new ArrayList<>();

    public ProductSpecification() {

    }

    @Override
    public @Nullable Predicate toPredicate(@NonNull Root<Product> productRoot, @NonNull CriteriaQuery<?> query, @NonNull CriteriaBuilder criteriaBuilder) {
        if (productFitter.getName() != null && !productFitter.getName().isBlank()) {
            Predicate predicate = criteriaBuilder.like(
                    criteriaBuilder.upper(productRoot.get("name")),"%s" + productFitter.getName().toUpperCase()+ "%s"
            );
            predicates.add(predicate);
        }
        if(productFitter.getBarcode() != null && !productFitter.getBarcode().isBlank()) {
            Predicate predicate = productRoot.get(productFitter.getBarcode()).in(predicates);
            predicates.add(predicate);
        }
        if (productFitter.getDescription() != null && !productFitter.getDescription().isBlank()) {
            Predicate predicate = productRoot.get(productFitter.getDescription()).in(predicates);
            predicates.add(predicate);
        }
        if (productFitter.getCategoryName() != null && !productFitter.getCategoryName().isBlank()) {
            Predicate predicate = productRoot.get(productFitter.getCategoryName()).in(predicates);
            predicates.add(predicate);
        }
        if(productFitter.getAvailableStock() != null){
            Predicate predicate = productRoot.get(String.valueOf(productFitter.getAvailableStock())).in(predicates);
            predicates.add(predicate);
        }
        if(productFitter.getBrandName() != null && !productFitter.getBrandName().isBlank()) {
            Predicate predicate = productRoot.get(productFitter.getBrandName()).in(predicates);
            predicates.add(predicate);
        }
        if (productFitter.getColourNames() != null && !productFitter.getColourNames().isEmpty()) {
            Predicate predicate  = productRoot.get(String.valueOf(productFitter.getColourNames())).in(predicates);
            predicates.add(predicate);
        }
        if (productFitter.getCategoryName() != null && !productFitter.getCategoryName().isBlank()) {
            Predicate predicate = productRoot.get(productFitter.getCategoryName()).in(predicates);
            predicates.add(predicate);
        }

        Predicate[] arr = predicates.toArray(Predicate[]::new);
        return criteriaBuilder.and(arr);
    }
}
