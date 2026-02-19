package kinkmatch.api.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(
        name = "taxonomy_nodes",
        indexes = {
                @Index(name = "idx_taxonomy_nodes_system_parent_order", columnList = "taxonomy_system_id, parent_id, display_order"),
                @Index(name = "idx_taxonomy_nodes_visible", columnList = "is_visible")
        }
)
public class TaxonomyNode {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "taxonomy_system_id", nullable = false)
    private TaxonomySystem taxonomySystem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private TaxonomyNode parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<TaxonomyNode> children = new HashSet<>();

    @Column(name = "is_visible", nullable = false)
    private boolean visible = true;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(nullable = false, updatable = false)
    private final Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "taxonomyNode", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<TaxonomyNodeTranslation> translations = new HashSet<>();

    @ManyToMany(mappedBy = "taxonomyNodes", fetch = FetchType.LAZY)
    private Set<Kink> kinks = new HashSet<>();

    public UUID getId() {
        return id;
    }

    public TaxonomySystem getTaxonomySystem() {
        return taxonomySystem;
    }

    public void setTaxonomySystem(TaxonomySystem taxonomySystem) {
        this.taxonomySystem = taxonomySystem;
    }

    public TaxonomyNode getParent() {
        return parent;
    }

    public void setParent(TaxonomyNode parent) {
        this.parent = parent;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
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

    public Set<TaxonomyNodeTranslation> getTranslations() {
        return translations;
    }

    public void addTranslation(TaxonomyNodeTranslation translation) {
        translation.setTaxonomyNode(this);
        this.translations.add(translation);
    }
}
