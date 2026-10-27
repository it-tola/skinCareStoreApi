package com.tola.rupp.kh.store.SkinCareStore.Repository;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Cart;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.CartItem;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CardItemDetailRepository extends JpaRepository<CartItem, UUID> {

    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    @EntityGraph(attributePaths = {"cart", "product"})
    List<CartItem> findByCart_User_Id(UUID userId);

    @EntityGraph(attributePaths = {"cart", "cart.user", "product"})
    List<CartItem> findByCart_User_IdAndIsActiveTrue(UUID userId);

    Optional<CartItem> findByCartAndProductAndIsActiveTrue(Cart cart, Product product);

    List<CartItem> findByCart_UserAndIsActiveTrue(User user);
}

