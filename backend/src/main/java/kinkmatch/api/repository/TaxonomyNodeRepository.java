package kinkmatch.api.repository;

import kinkmatch.api.model.TaxonomyNode;
import org.springframework.data.jpa.repository.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaxonomyNodeRepository extends JpaRepository<TaxonomyNode, UUID> {

    @Query("""
           select distinct taxonomyNode
           from TaxonomyNode taxonomyNode
           left join fetch taxonomyNode.translations
           where taxonomyNode.taxonomySystem.id = :systemId
           """)
    List<TaxonomyNode> findAllBySystemIdWithTranslations(UUID systemId);

    @Query("""
           select taxonomyNode
           from TaxonomyNode taxonomyNode
           left join fetch taxonomyNode.translations
           where taxonomyNode.id = :id
           """)
    Optional<TaxonomyNode> findByIdWithTranslations(UUID id);

    @Query("""
           select distinct taxonomyNode
           from TaxonomyNode taxonomyNode
           left join fetch taxonomyNode.translations
           where taxonomyNode.taxonomySystem.id = :systemId
             and taxonomyNode.visible = true
           """)
    List<TaxonomyNode> findVisibleBySystemIdWithTranslations(UUID systemId);

    @Query("""
           select taxonomyNode
           from TaxonomyNode taxonomyNode
           where taxonomyNode.visible = true
             and taxonomyNode.id = :id
             and taxonomyNode.taxonomySystem.visible = true
           """)
    Optional<TaxonomyNode> findVisibleByIdInVisibleSystem(UUID id);
}
