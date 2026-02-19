package kinkmatch.api.repository;

import kinkmatch.api.model.Kink;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface KinkRepository extends JpaRepository<Kink, UUID> {

    boolean existsBySlug(String slug);

    @Query("select distinct kink from Kink kink left join fetch kink.translations")
    List<Kink> findAllWithTranslations();

    @Query("select kink from Kink kink left join fetch kink.translations where kink.id = :id")
    Optional<Kink> findByIdWithTranslations(@Param("id") UUID id);

    @Query("""
           select distinct kink
           from Kink kink
           left join fetch kink.taxonomyNodes
           where kink.id = :id
           """)
    Optional<Kink> findByIdWithTaxonomyNodes(@Param("id") UUID id);
}
