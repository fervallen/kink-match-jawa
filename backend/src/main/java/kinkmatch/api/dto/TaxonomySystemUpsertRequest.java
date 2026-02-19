package kinkmatch.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public class TaxonomySystemUpsertRequest {

    @NotBlank(message = "Slug is required")
    public String slug;

    public boolean visible = true;

    public boolean defaultSystem = false;

    public int displayOrder = 0;

    @NotNull(message = "Translations are required")
    public Map<String, LocalizedName> translations; // must contain uk and en
}
