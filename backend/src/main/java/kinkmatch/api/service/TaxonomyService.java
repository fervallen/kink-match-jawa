package kinkmatch.api.service;

import kinkmatch.api.config.LocalizationProperties;
import kinkmatch.api.dto.*;
import kinkmatch.api.model.*;
import kinkmatch.api.repository.*;
import kinkmatch.api.service.exceptions.ConflictException;
import kinkmatch.api.service.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class TaxonomyService {

    private final TaxonomySystemRepository taxonomySystemRepository;
    private final TaxonomyNodeRepository taxonomyNodeRepository;
    private final LocalizationProperties localizationProperties;
    private final SlugNormalizer slugNormalizer;

    public TaxonomyService(
            TaxonomySystemRepository taxonomySystemRepository,
            TaxonomyNodeRepository taxonomyNodeRepository,
            LocalizationProperties localizationProperties,
            SlugNormalizer slugNormalizer
    ) {
        this.taxonomySystemRepository = taxonomySystemRepository;
        this.taxonomyNodeRepository = taxonomyNodeRepository;
        this.localizationProperties = localizationProperties;
        this.slugNormalizer = slugNormalizer;
    }

    @Transactional(readOnly = true)
    public List<TaxonomySystemPublicResponse> listVisibleSystems(String locale) {
        List<TaxonomySystem> systems = taxonomySystemRepository.findAllWithTranslations().stream()
                .filter(TaxonomySystem::isVisible)
                .sorted(Comparator.comparingInt(TaxonomySystem::getDisplayOrder))
                .toList();

        return systems.stream()
                .map(system -> toPublicSystemResponse(system, locale))
                .toList();
    }

    @Transactional(readOnly = true)
    public TaxonomySystemPublicResponse getVisibleDefaultSystem(String locale) {
        TaxonomySystem system = taxonomySystemRepository.findVisibleDefaultSystem()
                .orElseThrow(() -> new NotFoundException("Default taxonomy system not found"));
        return toPublicSystemResponse(system, locale);
    }

    @Transactional(readOnly = true)
    public TaxonomyTreeResponse getVisibleTree(UUID systemId, String locale) {
        TaxonomySystem system = taxonomySystemRepository.findByIdWithTranslations(systemId)
                .orElseThrow(() -> new NotFoundException("Taxonomy system not found"));

        if (!system.isVisible()) {
            throw new NotFoundException("Taxonomy system not found");
        }

        List<TaxonomyNode> nodes = taxonomyNodeRepository.findVisibleBySystemIdWithTranslations(systemId);

        Set<UUID> parentIds = new HashSet<>();
        for (TaxonomyNode node : nodes) {
            TaxonomyNode parent = node.getParent();
            if (parent != null) {
                parentIds.add(parent.getId());
            }
        }

        TaxonomyTreeResponse response = new TaxonomyTreeResponse();
        response.system = toPublicSystemResponse(system, locale);

        response.nodes = nodes.stream()
                .sorted(Comparator.comparingInt(TaxonomyNode::getDisplayOrder))
                .map(node -> toPublicTreeNode(node, locale, parentIds.contains(node.getId())))
                .toList();

        return response;
    }

    private TaxonomySystemPublicResponse toPublicSystemResponse(TaxonomySystem system, String locale) {
        TaxonomySystemTranslation translation = system.getTranslations().stream()
                .filter(t -> t.getLocale().equals(locale))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Taxonomy system translation not found"));

        TaxonomySystemPublicResponse response = new TaxonomySystemPublicResponse();
        response.id = system.getId();
        response.slug = system.getSlug();
        response.name = translation.getName();
        response.defaultSystem = system.isDefaultSystem();
        response.displayOrder = system.getDisplayOrder();
        return response;
    }

    private TaxonomyTreeNodePublicResponse toPublicTreeNode(TaxonomyNode node, String locale, boolean hasChildren) {
        TaxonomyNodeTranslation translation = node.getTranslations().stream()
                .filter(t -> t.getLocale().equals(locale))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Taxonomy node translation not found"));

        TaxonomyTreeNodePublicResponse response = new TaxonomyTreeNodePublicResponse();
        response.id = node.getId();
        response.parentId = node.getParent() == null ? null : node.getParent().getId();
        response.name = translation.getName();
        response.description = translation.getDescription();
        response.displayOrder = node.getDisplayOrder();
        response.hasChildren = hasChildren;
        return response;
    }

    @Transactional(readOnly = true)
    public List<TaxonomySystemResponse> listAllSystems() {
        return taxonomySystemRepository.findAllWithTranslations().stream()
                .sorted(Comparator.comparingInt(TaxonomySystem::getDisplayOrder))
                .map(this::toSystemResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaxonomySystemResponse getSystem(UUID id) {
        TaxonomySystem system = taxonomySystemRepository.findByIdWithTranslations(id)
                .orElseThrow(() -> new NotFoundException("Taxonomy system not found"));
        return toSystemResponse(system);
    }

    @Transactional
    public TaxonomySystemResponse createSystem(TaxonomySystemUpsertRequest request) {
        validateSystemUpsertRequest(request);

        String slug = normalizeSlugOrConflict(request.slug);
        if (taxonomySystemRepository.existsBySlug(slug)) {
            throw new ConflictException("Taxonomy system slug already exists");
        }

        TaxonomySystem system = new TaxonomySystem();
        system.setSlug(slug);
        system.setVisible(request.visible);
        system.setDefaultSystem(request.defaultSystem);
        system.setDisplayOrder(request.displayOrder);

        applySystemTranslations(system, request.translations);

        taxonomySystemRepository.save(system);

        if (system.isDefaultSystem()) {
            unsetDefaultOnOtherSystems(system.getId());
        }

        return toSystemResponse(system);
    }

    @Transactional
    public TaxonomySystemResponse updateSystem(UUID id, TaxonomySystemUpsertRequest request) {
        validateSystemUpsertRequest(request);

        TaxonomySystem system = taxonomySystemRepository.findByIdWithTranslations(id)
                .orElseThrow(() -> new NotFoundException("Taxonomy system not found"));

        String slug = normalizeSlugOrConflict(request.slug);
        if (!system.getSlug().equals(slug) && taxonomySystemRepository.existsBySlug(slug)) {
            throw new ConflictException("Taxonomy system slug already exists");
        }

        system.setSlug(slug);
        system.setVisible(request.visible);
        system.setDefaultSystem(request.defaultSystem);
        system.setDisplayOrder(request.displayOrder);

        system.getTranslations().clear();
        applySystemTranslations(system, request.translations);

        taxonomySystemRepository.save(system);

        if (system.isDefaultSystem()) {
            unsetDefaultOnOtherSystems(system.getId());
        }

        return toSystemResponse(system);
    }

    @Transactional
    public void deleteSystem(UUID id) {
        if (!taxonomySystemRepository.existsById(id)) {
            throw new NotFoundException("Taxonomy system not found");
        }
        taxonomySystemRepository.deleteById(id);
    }

    private void unsetDefaultOnOtherSystems(UUID currentDefaultId) {
        List<TaxonomySystem> systems = taxonomySystemRepository.findAll();
        for (TaxonomySystem system : systems) {
            if (!system.getId().equals(currentDefaultId) && system.isDefaultSystem()) {
                system.setDefaultSystem(false);
            }
        }
        taxonomySystemRepository.saveAll(systems);
    }

    private void validateSystemUpsertRequest(TaxonomySystemUpsertRequest request) {
        if (request == null || request.translations == null) {
            throw new ConflictException("Translations are required");
        }

        requireBothLocales(request.translations.keySet());

        for (String locale : request.translations.keySet()) {
            String normalizedLocale = normalizeLocale(locale);
            if (!localizationProperties.getSupportedLocales().contains(normalizedLocale)) {
                throw new ConflictException("Unsupported locale: " + locale);
            }
            LocalizedName translation = request.translations.get(locale);
            if (translation == null || translation.name == null || translation.name.isBlank()) {
                throw new ConflictException("Name is required for locale: " + locale);
            }
        }
    }

    private void applySystemTranslations(TaxonomySystem system, Map<String, LocalizedName> translations) {
        for (var entry : translations.entrySet()) {
            String locale = normalizeLocale(entry.getKey());
            LocalizedName data = entry.getValue();

            TaxonomySystemTranslation translation = new TaxonomySystemTranslation();
            translation.setLocale(locale);
            translation.setName(data.name);
            system.addTranslation(translation);
        }
    }

    private TaxonomySystemResponse toSystemResponse(TaxonomySystem system) {
        TaxonomySystemResponse response = new TaxonomySystemResponse();
        response.id = system.getId();
        response.slug = system.getSlug();
        response.visible = system.isVisible();
        response.defaultSystem = system.isDefaultSystem();
        response.displayOrder = system.getDisplayOrder();

        Map<String, LocalizedName> translations = new TreeMap<>();
        for (TaxonomySystemTranslation translation : system.getTranslations()) {
            LocalizedName data = new LocalizedName();
            data.name = translation.getName();
            translations.put(translation.getLocale(), data);
        }
        response.translations = translations;

        return response;
    }

    // ---------- ADMIN CRUD NODES ----------

    @Transactional(readOnly = true)
    public List<TaxonomyNodeResponse> listNodes(UUID systemId) {
        if (!taxonomySystemRepository.existsById(systemId)) {
            throw new NotFoundException("Taxonomy system not found");
        }

        return taxonomyNodeRepository.findAllBySystemIdWithTranslations(systemId).stream()
                .sorted(Comparator.comparingInt(TaxonomyNode::getDisplayOrder))
                .map(this::toNodeResponse)
                .toList();
    }

    @Transactional
    public TaxonomyNodeResponse createNode(UUID systemId, TaxonomyNodeUpsertRequest request) {
        validateNodeUpsertRequest(request);

        TaxonomySystem system = taxonomySystemRepository.findById(systemId)
                .orElseThrow(() -> new NotFoundException("Taxonomy system not found"));

        TaxonomyNode node = new TaxonomyNode();
        node.setTaxonomySystem(system);
        node.setVisible(request.visible);
        node.setDisplayOrder(request.displayOrder);

        if (request.parentId != null) {
            TaxonomyNode parent = taxonomyNodeRepository.findById(request.parentId)
                    .orElseThrow(() -> new ConflictException("Parent taxonomy node not found"));
            if (!parent.getTaxonomySystem().getId().equals(systemId)) {
                throw new ConflictException("Parent node must belong to the same taxonomy system");
            }
            node.setParent(parent);
        }

        applyNodeTranslations(node, request.translations);

        taxonomyNodeRepository.save(node);
        return toNodeResponse(node);
    }

    @Transactional
    public TaxonomyNodeResponse updateNode(UUID nodeId, TaxonomyNodeUpsertRequest request) {
        validateNodeUpsertRequest(request);

        TaxonomyNode node = taxonomyNodeRepository.findByIdWithTranslations(nodeId)
                .orElseThrow(() -> new NotFoundException("Taxonomy node not found"));

        node.setVisible(request.visible);
        node.setDisplayOrder(request.displayOrder);

        if (request.parentId != null && request.parentId.equals(nodeId)) {
            throw new ConflictException("Node cannot be its own parent");
        }

        if (request.parentId == null) {
            node.setParent(null);
        } else {
            TaxonomyNode parent = taxonomyNodeRepository.findById(request.parentId)
                    .orElseThrow(() -> new ConflictException("Parent taxonomy node not found"));

            if (!parent.getTaxonomySystem().getId().equals(node.getTaxonomySystem().getId())) {
                throw new ConflictException("Parent node must belong to the same taxonomy system");
            }
            node.setParent(parent);
        }

        node.getTranslations().clear();
        applyNodeTranslations(node, request.translations);

        taxonomyNodeRepository.save(node);
        return toNodeResponse(node);
    }

    @Transactional
    public void deleteNode(UUID nodeId) {
        if (!taxonomyNodeRepository.existsById(nodeId)) {
            throw new NotFoundException("Taxonomy node not found");
        }
        taxonomyNodeRepository.deleteById(nodeId);
    }

    private void validateNodeUpsertRequest(TaxonomyNodeUpsertRequest request) {
        if (request == null || request.translations == null) {
            throw new ConflictException("Translations are required");
        }

        requireBothLocales(request.translations.keySet());

        for (String locale : request.translations.keySet()) {
            String normalizedLocale = normalizeLocale(locale);
            if (!localizationProperties.getSupportedLocales().contains(normalizedLocale)) {
                throw new ConflictException("Unsupported locale: " + locale);
            }
            LocalizedNameWithDescription translation = request.translations.get(locale);
            if (translation == null || translation.name == null || translation.name.isBlank()) {
                throw new ConflictException("Name is required for locale: " + locale);
            }
        }
    }

    private void applyNodeTranslations(TaxonomyNode node, Map<String, LocalizedNameWithDescription> translations) {
        for (var entry : translations.entrySet()) {
            String locale = normalizeLocale(entry.getKey());
            LocalizedNameWithDescription data = entry.getValue();

            TaxonomyNodeTranslation translation = new TaxonomyNodeTranslation();
            translation.setLocale(locale);
            translation.setName(data.name);
            translation.setDescription(data.description);
            node.addTranslation(translation);
        }
    }

    private TaxonomyNodeResponse toNodeResponse(TaxonomyNode node) {
        TaxonomyNodeResponse response = new TaxonomyNodeResponse();
        response.id = node.getId();
        response.systemId = node.getTaxonomySystem().getId();
        response.parentId = node.getParent() == null ? null : node.getParent().getId();
        response.visible = node.isVisible();
        response.displayOrder = node.getDisplayOrder();

        Map<String, LocalizedNameWithDescription> translations = new TreeMap<>();
        for (TaxonomyNodeTranslation translation : node.getTranslations()) {
            LocalizedNameWithDescription data = new LocalizedNameWithDescription();
            data.name = translation.getName();
            data.description = translation.getDescription();
            translations.put(translation.getLocale(), data);
        }
        response.translations = translations;

        return response;
    }

    private void requireBothLocales(Set<String> locales) {
        String normalizedUkrainian = normalizeLocale("uk");
        String normalizedEnglish = normalizeLocale("en");

        Set<String> normalized = locales.stream().map(this::normalizeLocale).collect(java.util.stream.Collectors.toSet());
        if (!normalized.contains(normalizedUkrainian) || !normalized.contains(normalizedEnglish)) {
            throw new ConflictException("Translations must contain both 'uk' and 'en'");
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

    private String normalizeSlugOrConflict(String rawSlug) {
        try {
            return slugNormalizer.normalizeOrThrow(rawSlug);
        } catch (IllegalArgumentException exception) {
            throw new ConflictException(exception.getMessage());
        }
    }
}
