package kinkmatch.api.dto;

import java.util.Map;
import java.util.UUID;

public class TaxonomyNodeResponse {
    public UUID id;
    public UUID systemId;
    public UUID parentId;
    public boolean visible;
    public int displayOrder;
    public Map<String, LocalizedNameWithDescription> translations;
}
