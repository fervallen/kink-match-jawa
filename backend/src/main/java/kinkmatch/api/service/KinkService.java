package kinkmatch.api.service;

import kinkmatch.api.config.LocalizationProperties;
import kinkmatch.api.dto.*;
import kinkmatch.api.model.*;
import kinkmatch.api.repository.*;
import kinkmatch.api.service.exceptions.ConflictException;
import kinkmatch.api.service.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.regex.Pattern;

import java.util.*;

@Service
public class KinkService {

    private final KinkRepository kinkRepository;
    private final KinkTranslationRepository kinkTranslationRepository;
    private final LocalizationProperties localizationProperties;

    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");

    public KinkService(
            KinkRepository kinkRepository,
            KinkTranslationRepository kinkTranslationRepository,
            LocalizationProperties localizationProperties
    ) {
        this.kinkRepository = kinkRepository;
        this.kinkTranslationRepository = kinkTranslationRepository;
        this.localizationProperties = localizationProperties;
    }

    public List<KinkPublicResponse> listPublicByLocale(String locale) {
        return kinkTranslationRepository.findPublicByLocale(locale).stream()
                .map(translation -> toUserResponse(translation.getKink().getId(), translation))
                .toList();
    }

    public KinkPublicResponse getPublicByIdAndLocale(UUID kinkId, String locale) {
        return kinkTranslationRepository.findPublicByKinkIdAndLocale(kinkId, locale)
                .map(translation -> toUserResponse(kinkId, translation))
                .orElseThrow(() -> new NotFoundException("Public kink not found"));
    }

    private KinkPublicResponse toUserResponse(UUID kinkId, KinkTranslation translation) {
        KinkPublicResponse response = new KinkPublicResponse();
        response.id = kinkId;
        response.locale = translation.getLocale();
        response.name = translation.getName();
        response.description = translation.getDescription();
        return response;
    }

    private KinkPublicResponse toPublicResponse(UUID kinkId, KinkTranslation translation) {
        KinkPublicResponse response = new KinkPublicResponse();
        response.id = kinkId;
        response.slug = translation.getKink().getSlug();
        response.locale = translation.getLocale();
        response.name = translation.getName();
        response.description = translation.getDescription();
        return response;
    }

    @Transactional(readOnly = true)
    public List<KinkResponse> listAll() {
        return kinkRepository.findAllWithTranslations().stream()
                .map(this::toCrudResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public KinkResponse getById(UUID kinkId) {
        Kink kink = kinkRepository.findByIdWithTranslations(kinkId)
                .orElseThrow(() -> new NotFoundException("Kink not found"));
        return toCrudResponse(kink);
    }

    @Transactional
    public KinkResponse create(KinkUpsertRequest request) {
        validateUpsertRequest(request);

        Kink kink = new Kink();
        kink.setSlug(request.slug);
        kink.setVisible(request.visible);
        applyTranslationsReplaceAll(kink, request.translations);

        kinkRepository.save(kink);
        return toCrudResponse(kink);
    }

    @Transactional
    public KinkResponse update(UUID kinkId, KinkUpsertRequest request) {
        validateUpsertRequest(request);

        Kink kink = kinkRepository.findByIdWithTranslations(kinkId)
                .orElseThrow(() -> new NotFoundException("Kink not found"));

        kink.setSlug(request.slug);
        kink.setVisible(request.visible);
        applyTranslationsReplaceAll(kink, request.translations);

        kinkRepository.save(kink);
        return toCrudResponse(kink);
    }

    @Transactional
    public void delete(UUID kinkId) {
        if (!kinkRepository.existsById(kinkId)) {
            throw new NotFoundException("Kink not found");
        }
        kinkRepository.deleteById(kinkId);
    }

    private void validateUpsertRequest(KinkUpsertRequest request) {
        if (request == null) {
            throw new ConflictException("Request is required");
        }
        if (request.slug == null || request.slug.isBlank()) {
            throw new ConflictException("Slug is required");
        }

        String normalizedSlug = request.slug.trim().toLowerCase(Locale.ROOT);
        if (!SLUG_PATTERN.matcher(normalizedSlug).matches()) {
            throw new ConflictException("Slug format is invalid");
        }
        request.slug = normalizedSlug;

        if (request.translations == null || request.translations.isEmpty()) {
            throw new ConflictException("At least one translation is required");
        }

        Set<String> normalizedLocales = new HashSet<>();

        for (var entry : request.translations.entrySet()) {
            String locale = normalizeLocale(entry.getKey());
            if (!localizationProperties.getSupportedLocales().contains(locale)) {
                throw new ConflictException("Unsupported locale: " + entry.getKey());
            }

            KinkTranslationData data = entry.getValue();
            if (data == null) {
                throw new ConflictException("Translation data is required for locale: " + entry.getKey());
            }
            if (data.name == null || data.name.isBlank()) {
                throw new ConflictException("Name is required for locale: " + entry.getKey());
            }

            normalizedLocales.add(locale);
        }

        if (request.visible) {
            String requiredLocale = localizationProperties.getDefaultLocale();
            if (!normalizedLocales.contains(requiredLocale)) {
                throw new ConflictException("Translation is required for default locale: " + requiredLocale);
            }
        }
    }

    private String normalizeLocale(String locale) {
        if (locale == null) {
            return "";
        }
        String normalized = locale.trim().toLowerCase(Locale.ROOT);
        int dashIndex = normalized.indexOf('-');
        if (dashIndex > 0) {
            normalized = normalized.substring(0, dashIndex);
        }
        return normalized;
    }

    private void applyTranslationsReplaceAll(Kink kink, Map<String, KinkTranslationData> requestedTranslations) {
        Map<String, KinkTranslation> existingByLocale = new HashMap<>();
        for (KinkTranslation existing : kink.getTranslations()) {
            existingByLocale.put(existing.getLocale(), existing);
        }

        kink.getTranslations().removeIf(existing -> {
            String existingLocale = existing.getLocale();
            return requestedTranslations.keySet().stream()
                    .map(this::normalizeLocale)
                    .noneMatch(requestedLocale -> requestedLocale.equals(existingLocale));
        });

        for (var entry : requestedTranslations.entrySet()) {
            String locale = normalizeLocale(entry.getKey());
            KinkTranslationData data = entry.getValue();

            KinkTranslation translation = existingByLocale.get(locale);
            if (translation == null) {
                translation = new KinkTranslation();
                translation.setLocale(locale);
                translation.setName(data.name);
                translation.setDescription(data.description);
                kink.addTranslation(translation);
            } else {
                translation.setName(data.name);
                translation.setDescription(data.description);
            }
        }
    }

    private KinkResponse toCrudResponse(Kink kink) {
        KinkResponse response = new KinkResponse();
        response.id = kink.getId();
        response.slug = kink.getSlug();
        response.createdAt = kink.getCreatedAt();
        response.visible = kink.isVisible();

        Map<String, KinkTranslationData> translations = new TreeMap<>();
        for (KinkTranslation translation : kink.getTranslations()) {
            KinkTranslationData data = new KinkTranslationData();
            data.name = translation.getName();
            data.description = translation.getDescription();
            translations.put(translation.getLocale(), data);
        }
        response.translations = translations;

        return response;
    }
}
