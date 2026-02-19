package kinkmatch.api.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(
        name = "kinks",
        indexes = {
                @Index(name = "idx_kinks_is_visible", columnList = "is_visible")
        }
)
public class Kink {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "is_visible", nullable = false)
    private boolean visible = false;

    @Column(nullable = false, updatable = false)
    private final Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "kink", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<KinkTranslation> translations = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "kink_taxonomy_nodes",
            joinColumns = @JoinColumn(name = "kink_id"),
            inverseJoinColumns = @JoinColumn(name = "taxonomy_node_id"),
            uniqueConstraints = @UniqueConstraint(
                    name = "uq_kink_taxonomy_node",
                    columnNames = {"kink_id", "taxonomy_node_id"}
            )
    )
    private Set<TaxonomyNode> taxonomyNodes = new HashSet<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Set<KinkTranslation> getTranslations() {
        return translations;
    }

    public void addTranslation(KinkTranslation translation) {
        translation.setKink(this);
        this.translations.add(translation);
    }

    public Set<TaxonomyNode> getTaxonomyNodes() {
        return taxonomyNodes;
    }

    public void setTaxonomyNodes(Set<TaxonomyNode> taxonomyNodes) {
        this.taxonomyNodes = taxonomyNodes;
    }
}
