package com.tola.rupp.kh.store.SkinCareStore.specification;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.Data;
import org.jspecify.annotations.NonNull;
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
    public Predicate toPredicate(@NonNull Root<Product> root, @NonNull CriteriaQuery<?> query, @NonNull CriteriaBuilder cb) {

        List<Predicate> predicates = new ArrayList<>();

        if (productFitter.getName() != null && !productFitter.getName().isBlank()) {
            predicates.add(cb.like(cb.upper(root.get("name")), "%" + productFitter.getName().toUpperCase() + "%"));
        }

        if (productFitter.getBarcode() != null && !productFitter.getBarcode().isBlank()) {
            predicates.add(cb.equal(root.get("barcode"), productFitter.getBarcode()));
        }

        if (productFitter.getDescription() != null && !productFitter.getDescription().isBlank()) {
            predicates.add(cb.like(root.get("description"), "%" + productFitter.getDescription() + "%"));
        }

        if (productFitter.getAvailableStock() != null) {
            predicates.add(cb.equal(root.get("availableStock"), productFitter.getAvailableStock()));
        }

        if (productFitter.getBrandName() != null && !productFitter.getBrandName().isBlank()) {
            predicates.add(cb.equal(
                    root.join("brand").get("name"),  // join Brand, get name
                    productFitter.getBrandName()
            ));
        }
        if (productFitter.getCategoryName() != null && !productFitter.getCategoryName().isBlank()) {
            predicates.add(cb.equal(
                    root.join("category").get("name"),
                    productFitter.getCategoryName()
            ));
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    }
}

