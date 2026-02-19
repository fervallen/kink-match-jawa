package kinkmatch.api.dto;

import java.util.UUID;

public class TaxonomyTreeNodePublicResponse {
    public UUID id;
    public UUID parentId;
    public String name;
    public String description;
    public int displayOrder;
    public boolean hasChildren;
}
