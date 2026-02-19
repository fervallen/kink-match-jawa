package kinkmatch.api.service;

import kinkmatch.api.config.LocalizationProperties;
import org.springframework.stereotype.Component;

@Component
public class RequestContext {

    private final LocalizationProperties localizationProperties;
    private final ThreadLocal<String> localeHolder = new ThreadLocal<>();

    public RequestContext(LocalizationProperties localizationProperties) {
        this.localizationProperties = localizationProperties;
    }

    public void setLocale(String locale) {
        localeHolder.set(locale);
    }

    public String getLocaleOrDefault() {
        String locale = localeHolder.get();
        if (locale == null || locale.isBlank()) {
            return localizationProperties.getDefaultLocale();
        }
        return locale;
    }

    public void clear() {
        localeHolder.remove();
    }
}
