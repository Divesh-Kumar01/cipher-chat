package CipherChat.repository;

import CipherChat.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message,Long>{

    List<Message> findByType(String type);

    @Query("""
SELECT m FROM Message m
WHERE (m.sender=:sender AND m.receiver=:receiver)
OR (m.sender=:receiver AND m.receiver=:sender)
ORDER BY m.timestamp
""")
    List<Message> findPrivateChat(String sender,String receiver);

}