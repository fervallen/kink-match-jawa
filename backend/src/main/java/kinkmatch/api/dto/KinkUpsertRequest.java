package kinkmatch.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public class KinkUpsertRequest {

    @NotBlank(message = "Slug is required")
    public String slug;

    public boolean visible;

    @NotNull(message = "Translations are required")
    public Map<String, KinkTranslationData> translations;
}
