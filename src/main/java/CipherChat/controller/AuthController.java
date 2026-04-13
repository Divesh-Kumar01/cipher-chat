package CipherChat.controller;

import CipherChat.model.Message;
import CipherChat.model.User;
import CipherChat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @PostMapping("/register")
    public String register(@RequestBody User user){

        Optional<User> existing=userRepository.findByUsername(user.getUsername());

        if(existing.isPresent()){
            return "Username already exists";
        }

        userRepository.save(user);

        /* System message */

        Message msg = new Message();
        msg.setSender("SYSTEM");
        msg.setContent(user.getUsername()+" joined Cipher");
        msg.setType("GLOBAL");

        messagingTemplate.convertAndSend("/topic/public", msg);

        return "Registered successfully";

    }

    @GetMapping("/users")
    public List<String> getAllUsers(){

        return userRepository.findAll()
                .stream()
                .map(user -> user.getUsername())
                .toList();

    }

    @PostMapping("/login")
    public String login(@RequestBody User user){

        Optional<User> existing=userRepository.findByUsername(user.getUsername());

        if(existing.isEmpty()){
            return "User not found";
        }

        User dbUser=existing.get();

        if(!dbUser.getPassword().equals(user.getPassword())){
            return "Wrong password";
        }

        return "Login successful";

    }

}