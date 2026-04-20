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
    @GetMapping("/auth/profile")
    @ResponseBody
    public User getProfile(@RequestParam String username){

        return userRepository.findByUsername(username)
                .orElseGet(() -> {
                    User u = new User();
                    u.setUsername(username); // fallback
                    return u;
                });
    }


    @PostMapping("/auth/update-profile")
    @ResponseBody
    public String updateProfile(@RequestBody User user){

        User existing = userRepository
                .findByUsername(user.getUsername())
                .orElse(null);

        if(existing == null) return "User not found";

        existing.setBio(user.getBio());
        existing.setAvatar(user.getAvatar());

        userRepository.save(existing);

        return "Profile updated";
    }

    @PostMapping("/update-username")
    @ResponseBody
    public String updateUsername(@RequestBody User user){

        User existing = userRepository
                .findByUsername(user.getUsername())
                .orElse(null);

        if(existing == null) return "User not found";
        if(userRepository.findByUsername(user.getNewUsername()).isPresent()){
            return "Username already taken";
        }

        existing.setUsername(user.getNewUsername());

        userRepository.save(existing);

        return "Username updated";
    }
}