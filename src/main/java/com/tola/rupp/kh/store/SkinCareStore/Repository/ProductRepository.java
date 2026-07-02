package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    @EntityGraph(attributePaths = {
            "category",
            "colours",
            "brand"
    })
    @NonNull
    Optional<Product> findById(@NonNull UUID id);

    @EntityGraph(attributePaths = {
            "category",
            "brand",
            "colours",
    })
    @NonNull
    List<Product> findAll();
    @EntityGraph("Product.withRelations")
    Page<Product> findByIsActiveTrue(Pageable pageable);

    long countByIsActiveTrue();
    @EntityGraph(attributePaths = {"brand", "category","colours"})
    @NonNull
    Page<Product> findAll(@NonNull Specification<Product> spec, @NonNull Pageable pageable);

    List<Product> findByName(@NonNull String name);
}
