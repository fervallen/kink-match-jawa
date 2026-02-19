package kinkmatch.api.controller;

import jakarta.validation.Valid;
import kinkmatch.api.dto.*;
import kinkmatch.api.service.TaxonomyService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@PreAuthorize("hasRole('ADMIN')")
public class TaxonomyAdminController {

    private final TaxonomyService taxonomyService;

    public TaxonomyAdminController(TaxonomyService taxonomyService) {
        this.taxonomyService = taxonomyService;
    }

    @GetMapping("/api/taxonomy-systems")
    public List<TaxonomySystemResponse> listSystems() {
        return taxonomyService.listAllSystems();
    }

    @GetMapping("/api/taxonomy-systems/{id}")
    public TaxonomySystemResponse getSystem(@PathVariable UUID id) {
        return taxonomyService.getSystem(id);
    }

    @PostMapping("/api/taxonomy-systems")
    @ResponseStatus(HttpStatus.CREATED)
    public TaxonomySystemResponse createSystem(@Valid @RequestBody TaxonomySystemUpsertRequest request) {
        return taxonomyService.createSystem(request);
    }

    @PutMapping("/api/taxonomy-systems/{id}")
    public TaxonomySystemResponse updateSystem(@PathVariable UUID id, @Valid @RequestBody TaxonomySystemUpsertRequest request) {
        return taxonomyService.updateSystem(id, request);
    }

    @DeleteMapping("/api/taxonomy-systems/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSystem(@PathVariable UUID id) {
        taxonomyService.deleteSystem(id);
    }

    @GetMapping("/api/taxonomy-systems/{systemId}/nodes")
    public List<TaxonomyNodeResponse> listNodes(@PathVariable UUID systemId) {
        return taxonomyService.listNodes(systemId);
    }

    @PostMapping("/api/taxonomy-systems/{systemId}/nodes")
    @ResponseStatus(HttpStatus.CREATED)
    public TaxonomyNodeResponse createNode(@PathVariable UUID systemId, @Valid @RequestBody TaxonomyNodeUpsertRequest request) {
        return taxonomyService.createNode(systemId, request);
    }

    @PutMapping("/api/taxonomy-nodes/{nodeId}")
    public TaxonomyNodeResponse updateNode(@PathVariable UUID nodeId, @Valid @RequestBody TaxonomyNodeUpsertRequest request) {
        return taxonomyService.updateNode(nodeId, request);
    }

    @DeleteMapping("/api/taxonomy-nodes/{nodeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNode(@PathVariable UUID nodeId) {
        taxonomyService.deleteNode(nodeId);
    }
}
