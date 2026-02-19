package kinkmatch.api.dto;

import java.util.Map;
import java.util.UUID;

public class TaxonomySystemResponse {
    public UUID id;
    public String slug;
    public boolean visible;
    public boolean defaultSystem;
    public int displayOrder;
    public Map<String, LocalizedName> translations;
}
