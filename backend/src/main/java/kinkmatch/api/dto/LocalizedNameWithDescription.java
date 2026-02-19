package kinkmatch.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LocalizedNameWithDescription {

    @NotBlank(message = "Name is required")
    @Size(max = 120, message = "Name must be up to 120 characters")
    public String name;

    @Size(max = 5000, message = "Description is too long")
    public String description;
}
