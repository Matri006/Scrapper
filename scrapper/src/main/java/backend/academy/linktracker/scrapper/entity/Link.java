package backend.academy.linktracker.scrapper.entity;

import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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

    @OneToMany(mappedBy = "link", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<String> tags;

    @Column(name = "chatId")
    private Long chatId;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "last_checked")
    private LocalDateTime lastChecked;

    @Column(name = "type")
    private String type;

    public Link(String url, List<String> tags, Long chatId) {
        this.url = url;
        this.tags = tags;
        this.chatId = chatId;
        this.lastUpdated = LocalDateTime.now();
        this.lastChecked = LocalDateTime.now();
    }

    public Link(){}
}
