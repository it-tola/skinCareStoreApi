//package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;
//
//import com.tola.rupp.kh.store.SkinCareStore.Mapper.MessageMapper;
//import com.tola.rupp.kh.store.SkinCareStore.Repository.ConversationRepository;
//import com.tola.rupp.kh.store.SkinCareStore.Repository.MessageRepository;
//import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
//import com.tola.rupp.kh.store.SkinCareStore.common.entity.Conversation;
//import com.tola.rupp.kh.store.SkinCareStore.common.entity.Message;
//import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
//import com.tola.rupp.kh.store.SkinCareStore.dto.MessageResponse;
//import com.tola.rupp.kh.store.SkinCareStore.dto.SendMessageRequest;
//import com.tola.rupp.kh.store.SkinCareStore.service.ChatService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.messaging.simp.SimpMessagingTemplate;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//
//@Service
//@RequiredArgsConstructor
//public class ChatServiceImpl implements ChatService {
//    private final ConversationRepository conversationRepository;
//    private final MessageRepository messageRepository;
//    private final UserRepository userRepository;
//    private final MessageMapper messageMapper;
//    private final SimpMessagingTemplate messagingTemplate;
//
//
//    @Override
//    public MessageResponse sendMessage(SendMessageRequest request) {
//
//
//        User sender = getCurrentUser();
//
//
//        User receiver = userRepository.findById(request.getReceiverId())
//                .orElseThrow(() ->
//                        new RuntimeException(
//                                "Receiver not found: " + request.getReceiverId()
//                        )
//                );
//
//
//        User buyer;
//        User seller;
//
//
//        if(sender.getRole().name().equals("CUSTOMER")){
//
//            buyer = sender;
//            seller = receiver;
//
//        }else{
//
//            buyer = receiver;
//            seller = sender;
//
//        }
//
//
//        Conversation conversation =
//                conversationRepository
//                        .findByBuyerIdAndSellerIdAndProductIdOrBuyerIdAndSellerIdAndProductId(
//                                sender.getId(),
//                                receiver.getId(),
//                                request.getProductId(),
//
//                                receiver.getId(),
//                                sender.getId(),
//                                request.getProductId()
//                        )
//                        .orElseGet(() -> {
//
//                            Conversation c = new Conversation();
//
//                            c.setBuyer(sender);
//                            c.setSeller(receiver);
//                            c.setProductId(request.getProductId());
//
//                            c.setCreatedAt(LocalDateTime.now());
//
//                            return conversationRepository.save(c);
//
//                        });
//
//
//        Message message = new Message();
//
//        message.setConversation(conversation);
//
//        // Important: save real sender
//        message.setSender(sender);
//
//        message.setMessage(request.getMessage());
//
//        message.setCreatedAt(LocalDateTime.now());
//
//
//        messageRepository.save(message);
//
//
//        conversation.setLastMessage(
//                request.getMessage()
//        );
//
//        conversation.setLastMessageAt(
//                LocalDateTime.now()
//        );
//
//        conversationRepository.save(conversation);
//
//
//
//        MessageResponse response =
//                messageMapper.toResponse(message);
//
//
//        // send notification to receiver
//        messagingTemplate.convertAndSend(
//                "/topic/chat/" + receiver.getId(),
//                response
//        );
//
//
//        return response;
//    }
//    private User getCurrentUser() {
//
//        Authentication authentication = SecurityContextHolder
//                        .getContext()
//                        .getAuthentication();
//        if(authentication == null){
//            throw new RuntimeException("Authentication is null");
//        }
//        String login = authentication.getName();
//
//        return userRepository
//                .findByPhoneNumber(login)
//                .or(() -> userRepository.findByEmail(login))
//                .orElseThrow(() -> new RuntimeException("User not found: " + login));
//    }
//}
