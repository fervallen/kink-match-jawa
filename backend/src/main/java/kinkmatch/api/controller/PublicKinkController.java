package kinkmatch.api.controller;

import kinkmatch.api.dto.KinkPublicResponse;
import kinkmatch.api.service.KinkService;
import kinkmatch.api.service.RequestContext;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/kinks/public")
public class PublicKinkController {

    private final KinkService kinkService;
    private final RequestContext requestContext;

    public PublicKinkController(KinkService kinkService, RequestContext requestContext) {
        this.kinkService = kinkService;
        this.requestContext = requestContext;
    }

    @GetMapping
    public List<KinkPublicResponse> list() {
        String locale = requestContext.getLocaleOrDefault();
        return kinkService.listPublicByLocale(locale);
    }

    @GetMapping("/{id}")
    public KinkPublicResponse get(@PathVariable UUID id) {
        String locale = requestContext.getLocaleOrDefault();
        return kinkService.getPublicByIdAndLocale(id, locale);
    }
}
