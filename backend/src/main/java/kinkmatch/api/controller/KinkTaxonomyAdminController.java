package kinkmatch.api.controller;

import kinkmatch.api.dto.KinkPublicResponse;
import kinkmatch.api.dto.TaxonomyNodeKinksPublicResponse;
import kinkmatch.api.model.TaxonomyNode;
import kinkmatch.api.model.TaxonomyNodeTranslation;
import kinkmatch.api.repository.KinkTranslationRepository;
import kinkmatch.api.repository.TaxonomyNodeRepository;
import kinkmatch.api.service.RequestContext;
import kinkmatch.api.service.exceptions.NotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/taxonomy-nodes/public")
public class TaxonomyNodePublicController {

    private final TaxonomyNodeRepository taxonomyNodeRepository;
    private final KinkTranslationRepository kinkTranslationRepository;
    private final RequestContext requestContext;

    public TaxonomyNodePublicController(
            TaxonomyNodeRepository taxonomyNodeRepository,
            KinkTranslationRepository kinkTranslationRepository,
            RequestContext requestContext
    ) {
        this.taxonomyNodeRepository = taxonomyNodeRepository;
        this.kinkTranslationRepository = kinkTranslationRepository;
        this.requestContext = requestContext;
    }

    @GetMapping("/{nodeId}/kinks")
    public TaxonomyNodeKinksPublicResponse listKinks(@PathVariable UUID nodeId) {
        String locale = requestContext.getLocaleOrDefault();

        TaxonomyNode node = taxonomyNodeRepository.findVisibleByIdInVisibleSystem(nodeId)
                .orElseThrow(() -> new NotFoundException("Taxonomy node not found"));

        String nodeName = node.getTranslations().stream()
                .filter(translation -> translation.getLocale().equals(locale))
                .findFirst()
                .map(TaxonomyNodeTranslation::getName)
                .orElseThrow(() -> new NotFoundException("Taxonomy node translation not found"));

        List<KinkPublicResponse> kinks = node.getKinks().stream()
                .filter(kink -> kink.isVisible())
                .map(kink -> kinkTranslationRepository.findByKinkIdAndLocale(kink.getId(), locale)
                        .map(translation -> {
                            KinkPublicResponse response = new KinkPublicResponse();
                            response.id = kink.getId();
                            response.slug = kink.getSlug();
                            response.locale = translation.getLocale();
                            response.name = translation.getName();
                            response.description = translation.getDescription();
                            return response;
                        })
                        .orElse(null))
                .filter(response -> response != null)
                .toList();

        TaxonomyNodeKinksPublicResponse response = new TaxonomyNodeKinksPublicResponse();
        response.nodeId = node.getId();
        response.nodeName = nodeName;
        response.kinks = kinks;
        return response;
    }
}
