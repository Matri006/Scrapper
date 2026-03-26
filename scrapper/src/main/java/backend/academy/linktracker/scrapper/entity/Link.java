package backend.academy.linktracker.scrapper.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "links")
public class Link {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "url")
    private String url;

    @ManyToOne
    @JoinColumn(name = "chat_id", nullable = false)
    private Chat chat;

    @OneToMany(mappedBy = "link", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tag> tags;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "last_checked")
    private LocalDateTime lastChecked;

    @Column(name = "type")
    private String type;

    public Link(String url, List<Tag> tags, Chat chat) {
        this.url = url;
        this.tags = tags;
        this.chat = chat;
        this.lastUpdated = LocalDateTime.now();
        this.lastChecked = LocalDateTime.now();
    }

    public Link(String url, Chat chat) {
        this.url = url;
        this.chat = chat;
        this.lastUpdated = LocalDateTime.now();
        this.lastChecked = LocalDateTime.now();
    }

    public Link() {}
}
