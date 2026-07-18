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
//@Table(name = "tbl_messages")
//@Getter
//@Setter
//public class Message {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    @Column(name = "message_id")
//    private UUID messageId;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "conversation_id")
//    private Conversation conversation;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "sender_id")
//    private User sender;
//
//    @Column(columnDefinition = "TEXT")
//    private String message;
//
//    @Column(name = "is_read")
//    private Boolean isRead = false;
//
//    private LocalDateTime createdAt;
//}