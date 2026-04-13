package CipherChat.service;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class UserService {

    private final Set<String> onlineUsers = new HashSet<>();

    public boolean userConnected(String username){

        /* return true only if user was NOT already online */

        return onlineUsers.add(username);
    }

    public void userDisconnected(String username){
        onlineUsers.remove(username);
    }

    public Set<String> getOnlineUsers(){
        return onlineUsers;
    }

}