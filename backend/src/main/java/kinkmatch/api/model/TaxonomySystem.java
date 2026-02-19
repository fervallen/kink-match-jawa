package kinkmatch.api.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(
        name = "taxonomy_systems",
        indexes = {
                @Index(name = "idx_taxonomy_systems_visible_order", columnList = "is_visible, display_order")
        }
)
public class TaxonomySystem {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "is_visible", nullable = false)
    private boolean visible = true;

    @Column(name = "is_default", nullable = false)
    private boolean defaultSystem = false;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(nullable = false, updatable = false)
    private final Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "taxonomySystem", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<TaxonomySystemTranslation> translations = new HashSet<>();

    @OneToMany(mappedBy = "taxonomySystem", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<TaxonomyNode> nodes = new HashSet<>();

    public UUID getId() {
        return id;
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

    public boolean isDefaultSystem() {
        return defaultSystem;
    }

    public void setDefaultSystem(boolean defaultSystem) {
        this.defaultSystem = defaultSystem;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Set<TaxonomySystemTranslation> getTranslations() {
        return translations;
    }

    public void addTranslation(TaxonomySystemTranslation translation) {
        translation.setTaxonomySystem(this);
        this.translations.add(translation);
    }
}
