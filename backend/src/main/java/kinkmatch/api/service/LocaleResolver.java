package kinkmatch.api.service;

import kinkmatch.api.config.LocalizationProperties;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class LocaleResolver {

    private final LocalizationProperties localizationProperties;

    public LocaleResolver(LocalizationProperties localizationProperties) {
        this.localizationProperties = localizationProperties;
    }

    public String resolveLocaleOrDefault(String acceptLanguageHeader) {
        String defaultLocale = localizationProperties.getDefaultLocale();

        if (acceptLanguageHeader == null || acceptLanguageHeader.isBlank()) {
            return defaultLocale;
        }

        try {
            var ranges = Locale.LanguageRange.parse(acceptLanguageHeader);

            for (Locale.LanguageRange range : ranges) {
                String rangeValue = range.getRange();
                if (rangeValue == null) {
                    continue;
                }

                String normalizedLanguage = rangeValue.trim().toLowerCase(Locale.ROOT);
                int dashIndex = normalizedLanguage.indexOf('-');
                if (dashIndex > 0) {
                    normalizedLanguage = normalizedLanguage.substring(0, dashIndex);
                }

                if (localizationProperties.getSupportedLocales().contains(normalizedLanguage)) {
                    return normalizedLanguage;
                }
            }
        } catch (IllegalArgumentException ignored) {
            // fall back
        }

        return defaultLocale;
    }
}
