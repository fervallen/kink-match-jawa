package kinkmatch.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public class KinkTaxonomyNodesRequest {

    @NotNull(message = "Node IDs are required")
    public List<UUID> nodeIds;
}
