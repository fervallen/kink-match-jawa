package kinkmatch.api.controller;

import jakarta.validation.Valid;
import kinkmatch.api.dto.KinkResponse;
import kinkmatch.api.dto.KinkUpsertRequest;
import kinkmatch.api.service.KinkService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/kinks")
@PreAuthorize("hasRole('ADMIN')")
public class KinkController {

    private final KinkService kinkService;

    public KinkController(KinkService kinkService) {
        this.kinkService = kinkService;
    }

    @GetMapping
    public List<KinkResponse> listAll() {
        return kinkService.listAll();
    }

    @GetMapping("/{id}")
    public KinkResponse getById(@PathVariable UUID id) {
        return kinkService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KinkResponse create(@Valid @RequestBody KinkUpsertRequest request) {
        return kinkService.create(request);
    }

    @PutMapping("/{id}")
    public KinkResponse update(@PathVariable UUID id, @Valid @RequestBody KinkUpsertRequest request) {
        return kinkService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        kinkService.delete(id);
    }
}
