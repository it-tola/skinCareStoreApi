//package com.tola.rupp.kh.store.SkinCareStore.common.entity;
//
//import jakarta.persistence.*;
//import lombok.Getter;
//import lombok.Setter;
//
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//@Entity
//@Table(name = "tbl_conversations")
//@Getter
//@Setter
//public class Conversation {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    @Column(name = "conversation_id")
//    private UUID conversationId;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "buyer_id", nullable = false)
//    private User buyer;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "seller_id", nullable = false)
//    private User seller;
//
//    @Column(name = "product_id", nullable = false)
//    private UUID productId;
//
//    @Column(columnDefinition = "TEXT")
//    private String lastMessage;
//
//    private LocalDateTime lastMessageAt;
//
//    private LocalDateTime createdAt;
//}