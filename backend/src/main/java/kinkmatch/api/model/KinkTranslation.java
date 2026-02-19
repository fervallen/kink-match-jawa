package kinkmatch.api.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "kink_translations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_kink_translation_kink_locale", columnNames = {"kink_id", "locale"})
        },
        indexes = {
                @Index(name = "idx_kink_translations_locale", columnList = "locale"),
                @Index(name = "idx_kink_translations_kink_id", columnList = "kink_id")
        }
)
public class KinkTranslation {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "kink_id", nullable = false)
    private Kink kink;

    @Column(nullable = false, length = 2)
    private String locale;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    public UUID getId() {
        return id;
    }

    public Kink getKink() {
        return kink;
    }

    public void setKink(Kink kink) {
        this.kink = kink;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
