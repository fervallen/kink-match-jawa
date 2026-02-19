package kinkmatch.api.repository;

import kinkmatch.api.model.TaxonomySystem;
import org.springframework.data.jpa.repository.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaxonomySystemRepository extends JpaRepository<TaxonomySystem, UUID> {

    boolean existsBySlug(String slug);

    @Query("select distinct taxonomySystem from TaxonomySystem taxonomySystem left join fetch taxonomySystem.translations")
    List<TaxonomySystem> findAllWithTranslations();

    @Query("select taxonomySystem from TaxonomySystem taxonomySystem left join fetch taxonomySystem.translations where taxonomySystem.id = :id")
    Optional<TaxonomySystem> findByIdWithTranslations(UUID id);

    @Query("""
           select taxonomySystem
           from TaxonomySystem taxonomySystem
           where taxonomySystem.visible = true
             and taxonomySystem.defaultSystem = true
           """)
    Optional<TaxonomySystem> findVisibleDefaultSystem();
}
