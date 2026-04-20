package CipherChat.service;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class UserService {

    private final Map<String, Integer> users = new HashMap<>();

    public boolean userConnected(String username){

        users.put(username, users.getOrDefault(username,0)+1);

        return users.get(username)==1; // first connection
    }

    public void userDisconnected(String username){

        if(!users.containsKey(username)) return;

        users.put(username, users.get(username)-1);

        if(users.get(username)<=0){
            users.remove(username);
        }
    }

    public Set<String> getOnlineUsers(){
        return users.keySet();
    }
}