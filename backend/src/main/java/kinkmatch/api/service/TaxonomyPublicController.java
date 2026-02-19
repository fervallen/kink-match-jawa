package kinkmatch.api.controller;

import kinkmatch.api.dto.TaxonomySystemPublicResponse;
import kinkmatch.api.dto.TaxonomyTreeResponse;
import kinkmatch.api.service.RequestContext;
import kinkmatch.api.service.TaxonomyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/taxonomy-systems/public")
public class TaxonomyPublicController {

    private final TaxonomyService taxonomyService;
    private final RequestContext requestContext;

    public TaxonomyPublicController(TaxonomyService taxonomyService, RequestContext requestContext) {
        this.taxonomyService = taxonomyService;
        this.requestContext = requestContext;
    }

    @GetMapping
    public List<TaxonomySystemPublicResponse> list() {
        String locale = requestContext.getLocaleOrDefault();
        return taxonomyService.listVisibleSystems(locale);
    }

    @GetMapping("/default")
    public TaxonomySystemPublicResponse getDefault() {
        String locale = requestContext.getLocaleOrDefault();
        return taxonomyService.getVisibleDefaultSystem(locale);
    }

    @GetMapping("/{systemId}/tree")
    public TaxonomyTreeResponse getTree(@PathVariable UUID systemId) {
        String locale = requestContext.getLocaleOrDefault();
        return taxonomyService.getVisibleTree(systemId, locale);
    }
}
