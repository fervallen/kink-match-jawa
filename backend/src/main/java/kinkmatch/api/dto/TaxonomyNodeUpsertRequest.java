package kinkmatch.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public class TaxonomyNodeUpsertRequest {

    public UUID parentId;

    public boolean visible = true;

    public int displayOrder = 0;

    @NotNull(message = "Translations are required")
    public Map<String, LocalizedNameWithDescription> translations; // must contain uk and en
}
