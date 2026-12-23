package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Catálogo imutável de habitantes conhecidos pelo mundo.
 *
 * A estrutura é independente de entidades carregadas e adequada para ser
 * serializada por uma camada de persistência do mundo. Não cria população
 * automaticamente: só contém perfis explicitamente cadastrados.
 */
public final class PopulationDirectory {
    private static final PopulationDirectory EMPTY = new PopulationDirectory(Map.of());

    private final Map<String, InhabitantProfile> inhabitants;
    private final Map<String, List<InhabitantProfile>> residentsByLocation;
    private final Map<String, List<InhabitantProfile>> workersByLocation;

    private PopulationDirectory(Map<String, InhabitantProfile> inhabitants) {
        this.inhabitants = Collections.unmodifiableMap(new TreeMap<>(inhabitants));
        this.residentsByLocation = indexBy(this.inhabitants.values(), true);
        this.workersByLocation = indexBy(this.inhabitants.values(), false);
    }

    private static Map<String, List<InhabitantProfile>> indexBy(
            Collection<InhabitantProfile> profiles,
            boolean residence
    ) {
        Map<String, List<InhabitantProfile>> mutable = new TreeMap<>();
        for (InhabitantProfile profile : profiles) {
            String locationId = residence ? profile.homeLocationId() : profile.workLocationId();
            if (locationId != null) {
                mutable.computeIfAbsent(locationId, ignored -> new ArrayList<>()).add(profile);
            }
        }
        Map<String, List<InhabitantProfile>> immutable = new TreeMap<>();
        mutable.forEach((location, entries) -> immutable.put(location, List.copyOf(entries)));
        return Collections.unmodifiableMap(immutable);
    }

    public static PopulationDirectory empty() {
        return EMPTY;
    }

    public static PopulationDirectory of(Collection<InhabitantProfile> profiles) {
        Objects.requireNonNull(profiles, "profiles");
        Map<String, InhabitantProfile> entries = new TreeMap<>();
        for (InhabitantProfile profile : profiles) {
            Objects.requireNonNull(profile, "profile");
            if (entries.putIfAbsent(profile.id(), profile) != null)
                throw new IllegalArgumentException("ID de habitante duplicado: " + profile.id());
        }
        return entries.isEmpty() ? EMPTY : new PopulationDirectory(entries);
    }

    public int size() {
        return inhabitants.size();
    }

    public boolean isEmpty() {
        return inhabitants.isEmpty();
    }

    public Optional<InhabitantProfile> find(String id) {
        return Optional.ofNullable(inhabitants.get(id));
    }

    public Collection<InhabitantProfile> all() {
        return inhabitants.values();
    }

    /** Retorna uma nova versão; o catálogo original permanece inalterado. */
    public PopulationDirectory with(InhabitantProfile profile) {
        Objects.requireNonNull(profile, "profile");
        Map<String, InhabitantProfile> next = new TreeMap<>(inhabitants);
        if (next.putIfAbsent(profile.id(), profile) != null)
            throw new IllegalArgumentException("ID de habitante já cadastrado: " + profile.id());
        return new PopulationDirectory(next);
    }

    /** Substitui somente um perfil que já exista. */
    public PopulationDirectory replacing(InhabitantProfile profile) {
        Objects.requireNonNull(profile, "profile");
        if (!inhabitants.containsKey(profile.id()))
            throw new IllegalArgumentException("Habitante não cadastrado: " + profile.id());
        Map<String, InhabitantProfile> next = new TreeMap<>(inhabitants);
        next.put(profile.id(), profile);
        return new PopulationDirectory(next);
    }

    /** Retorna uma nova versão sem o perfil indicado. */
    public PopulationDirectory without(String id) {
        if (!inhabitants.containsKey(id)) return this;
        Map<String, InhabitantProfile> next = new TreeMap<>(inhabitants);
        next.remove(id);
        return next.isEmpty() ? EMPTY : new PopulationDirectory(next);
    }

    /** Consulta perfis pela localidade residencial, sem carregar entidades. */
    public List<InhabitantProfile> residentsOf(String locationId) {
        Objects.requireNonNull(locationId, "locationId");
        return residentsByLocation.getOrDefault(locationId, List.of());
    }

    /** Consulta perfis pelo local de trabalho, sem inferir profissão. */
    public List<InhabitantProfile> workersAt(String locationId) {
        Objects.requireNonNull(locationId, "locationId");
        return workersByLocation.getOrDefault(locationId, List.of());
    }
}
