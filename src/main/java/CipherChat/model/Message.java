package CipherChat.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sender;

    private String receiver;

    private String content;

    private String type; // PUBLIC or PRIVATE

    private LocalDateTime timestamp;

    public Message(){}

    public Long getId(){ return id; }

    public String getSender(){ return sender; }

    public String getReceiver(){ return receiver; }

    public String getContent(){ return content; }

    public String getType(){ return type; }

    public LocalDateTime getTimestamp(){ return timestamp; }

    public void setId(Long id){ this.id=id; }

    public void setSender(String sender){ this.sender=sender; }

    public void setReceiver(String receiver){ this.receiver=receiver; }

    public void setContent(String content){ this.content=content; }

    public void setType(String type){ this.type=type; }

    public void setTimestamp(LocalDateTime timestamp){ this.timestamp=timestamp; }
}