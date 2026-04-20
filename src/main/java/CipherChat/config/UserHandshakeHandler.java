package CipherChat.config;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Arrays;
import java.util.Map;

public class UserHandshakeHandler extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(
            ServerHttpRequest request,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        String query = request.getURI().getQuery();

        if(query == null){
            return () -> "anonymous";
        }

        String username = Arrays.stream(query.split("&"))
                .filter(q -> q.startsWith("username="))
                .map(q -> q.split("=")[1])
                .findFirst()
                .orElse("anonymous");

        return () -> username;
    }
}