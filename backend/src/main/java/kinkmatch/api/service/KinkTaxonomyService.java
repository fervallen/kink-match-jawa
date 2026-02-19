package kinkmatch.api.service;

import kinkmatch.api.dto.KinkTaxonomyNodesRequest;
import kinkmatch.api.model.Kink;
import kinkmatch.api.model.TaxonomyNode;
import kinkmatch.api.repository.KinkRepository;
import kinkmatch.api.repository.TaxonomyNodeRepository;
import kinkmatch.api.service.exceptions.ConflictException;
import kinkmatch.api.service.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class KinkTaxonomyService {

    private final KinkRepository kinkRepository;
    private final TaxonomyNodeRepository taxonomyNodeRepository;

    public KinkTaxonomyService(KinkRepository kinkRepository, TaxonomyNodeRepository taxonomyNodeRepository) {
        this.kinkRepository = kinkRepository;
        this.taxonomyNodeRepository = taxonomyNodeRepository;
    }

    @Transactional
    public void setKinkTaxonomyNodes(UUID kinkId, KinkTaxonomyNodesRequest request) {
        if (request == null || request.nodeIds == null) {
            throw new ConflictException("Node IDs are required");
        }

        Kink kink = kinkRepository.findByIdWithTaxonomyNodes(kinkId)
                .orElseThrow(() -> new NotFoundException("Kink not found"));

        List<TaxonomyNode> nodes = taxonomyNodeRepository.findAllById(request.nodeIds);
        if (nodes.size() != new HashSet<>(request.nodeIds).size()) {
            throw new ConflictException("Some taxonomy nodes were not found");
        }

        kink.getTaxonomyNodes().clear();
        kink.getTaxonomyNodes().addAll(nodes);

        kinkRepository.save(kink);
    }
}
