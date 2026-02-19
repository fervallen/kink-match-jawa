package kinkmatch.api.dto;

import java.util.List;
import java.util.UUID;

public class TaxonomyNodeKinksPublicResponse {

    public UUID nodeId;
    public String nodeName;
    public List<KinkPublicResponse> kinks;
}
