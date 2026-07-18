//package com.tola.rupp.kh.store.SkinCareStore.Repository;
//
//import com.tola.rupp.kh.store.SkinCareStore.common.entity.Conversation;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.Optional;
//import java.util.UUID;
//
//@Repository
//public interface ConversationRepository
//        extends JpaRepository<Conversation, UUID>{
//
//
//    Optional<Conversation>
//    findByBuyerIdAndSellerIdAndProductId(
//            UUID buyerId,
//            UUID sellerId,
//            UUID productId
//    );
//
//
//    Optional<Conversation>
//    findByBuyerIdAndSellerIdAndProductIdOrBuyerIdAndSellerIdAndProductId(
//            UUID buyerId,
//            UUID sellerId,
//            UUID productId,
//            UUID sellerId2,
//            UUID buyerId2,
//            UUID productId2
//    );
//
//}