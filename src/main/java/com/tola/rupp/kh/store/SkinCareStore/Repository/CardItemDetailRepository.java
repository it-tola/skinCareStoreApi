package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Cart;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.CartItem;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CardItemDetailRepository extends JpaRepository<CartItem , UUID> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
//    List<CartItem> findByCart_User_Id(UUID userId);

    @EntityGraph(attributePaths = {"cart", "product"})
    List<CartItem> findByCart_User_Id(UUID userId);
//    @NonNull List<CartItem> findAll();
}

