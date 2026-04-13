package CipherChat.controller;

import CipherChat.model.Message;
import CipherChat.repository.MessageRepository;
import CipherChat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserService userService;


    // GLOBAL CHAT
    @MessageMapping("/send-message")
    public void sendGlobalMessage(@Payload Message message){

        message.setType("GLOBAL");
        message.setTimestamp(LocalDateTime.now());

        messageRepository.save(message);

        messagingTemplate.convertAndSend("/topic/public", message);

    }

    @MessageMapping("/typing")
    public void typing(@Payload Message message){

        if("PRIVATE".equals(message.getType())){

            messagingTemplate.convertAndSend(
                    "/topic/private/" + message.getReceiver() + "/typing",
                    message.getSender()
            );

        }else{

            messagingTemplate.convertAndSend(
                    "/topic/typing",
                    message.getSender()
            );

        }

    }

    // PRIVATE CHAT
    @MessageMapping("/private-message")
    public void sendPrivateMessage(@Payload Message message){

        message.setType("PRIVATE");
        message.setTimestamp(LocalDateTime.now());

        messageRepository.save(message);

        messagingTemplate.convertAndSend(
                "/topic/private/" + message.getReceiver(),
                message
        );

    }


    // USER JOIN
    @MessageMapping("/join")
    public void join(@Payload String username){

        boolean isNewUser = userService.userConnected(username);

        messagingTemplate.convertAndSend(
                "/topic/users",
                userService.getOnlineUsers()
        );

        /* Send message only if first connection */

        if(isNewUser){

            Message msg = new Message();
            msg.setSender("SYSTEM");
            msg.setContent(username + " came online");
            msg.setType("GLOBAL");

            messagingTemplate.convertAndSend("/topic/public", msg);

        }

    }

    @MessageMapping("/leave")
    public void leave(@Payload String username){

        userService.userDisconnected(username);

        messagingTemplate.convertAndSend(
                "/topic/users",
                userService.getOnlineUsers()
        );

        /* System message */

        Message msg = new Message();
        msg.setSender("SYSTEM");
        msg.setContent(username + " went offline");
        msg.setType("GLOBAL");

        messagingTemplate.convertAndSend("/topic/public", msg);

    }

    @GetMapping("/messages/global")
    @ResponseBody
    public List<Message> getGlobalMessages(){

        return messageRepository.findByType("GLOBAL");

    }
    @GetMapping("/messages/private")
    @ResponseBody
    public List<Message> getPrivateMessages(
            @RequestParam String sender,
            @RequestParam String receiver){

        return messageRepository.findPrivateChat(sender,receiver);

    }

}