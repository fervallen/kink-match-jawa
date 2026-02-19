package kinkmatch.api.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "taxonomy_system_translations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_taxonomy_system_translation_system_locale",
                        columnNames = {"taxonomy_system_id", "locale"}
                )
        },
        indexes = {
                @Index(name = "idx_taxonomy_system_translations_locale", columnList = "locale")
        }
)
public class TaxonomySystemTranslation {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "taxonomy_system_id", nullable = false)
    private TaxonomySystem taxonomySystem;

    @Column(nullable = false, length = 10)
    private String locale;

    @Column(nullable = false, length = 120)
    private String name;

    public UUID getId() {
        return id;
    }

    public TaxonomySystem getTaxonomySystem() {
        return taxonomySystem;
    }

    public void setTaxonomySystem(TaxonomySystem taxonomySystem) {
        this.taxonomySystem = taxonomySystem;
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
}
