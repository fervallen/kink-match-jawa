package kinkmatch.api.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "taxonomy_node_translations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_taxonomy_node_translation_node_locale",
                        columnNames = {"taxonomy_node_id", "locale"}
                )
        },
        indexes = {
                @Index(name = "idx_taxonomy_node_translations_locale", columnList = "locale")
        }
)
public class TaxonomyNodeTranslation {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "taxonomy_node_id", nullable = false)
    private TaxonomyNode taxonomyNode;

    @Column(nullable = false, length = 10)
    private String locale;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    public UUID getId() {
        return id;
    }

    public TaxonomyNode getTaxonomyNode() {
        return taxonomyNode;
    }

    public void setTaxonomyNode(TaxonomyNode taxonomyNode) {
        this.taxonomyNode = taxonomyNode;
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
