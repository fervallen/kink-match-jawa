package kinkmatch.api.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class KinkResponse {
    public UUID id;
    public String slug;
    public Instant createdAt;
    public boolean visible;
    public Map<String, KinkTranslationData> translations;
}
