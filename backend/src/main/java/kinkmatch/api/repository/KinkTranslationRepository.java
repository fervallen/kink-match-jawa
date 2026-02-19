package kinkmatch.api.repository;

import kinkmatch.api.model.KinkTranslation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface KinkTranslationRepository extends JpaRepository<KinkTranslation, UUID> {

    Optional<KinkTranslation> findByKinkIdAndLocale(UUID kinkId, String locale);

    List<KinkTranslation> findByLocale(String locale);

    @Query("""
           select kinkTranslation
           from KinkTranslation kinkTranslation
           join kinkTranslation.kink kink
           where kink.visible = true
             and kinkTranslation.locale = :locale
           """)
    List<KinkTranslation> findPublicByLocale(@Param("locale") String locale);

    @Query("""
           select kinkTranslation
           from KinkTranslation kinkTranslation
           join kinkTranslation.kink kink
           where kink.visible = true
             and kink.id = :kinkId
             and kinkTranslation.locale = :locale
           """)
    Optional<KinkTranslation> findPublicByKinkIdAndLocale(
            @Param("kinkId") UUID kinkId,
            @Param("locale") String locale
    );
}
