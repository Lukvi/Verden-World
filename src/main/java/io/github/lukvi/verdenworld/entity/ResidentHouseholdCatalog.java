package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.core.HouseholdGrouping;
import io.github.lukvi.verdenworld.core.SettlementDemographics;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/** Agrupa os moradores virtuais em lares persistentes e determinísticos. */
public final class ResidentHouseholdCatalog {
    public record Member(String residentId, String name, String role, int memberIndex) { }
    public record Household(String id, String settlementId, int centerX, int centerZ, List<Member> members) {
        public Household { members = List.copyOf(members); }
        public int size() { return members.size(); }
        public String summaryFor(String residentId) {
            StringJoiner others = new StringJoiner(", ");
            String role = "familiar";
            for (Member member : members) {
                if (member.residentId().equals(residentId)) role = member.role();
                else others.add(member.name());
            }
            return "Meu lar fica em " + settlementId + ". Sou " + role
                    + (others.length() == 0 ? " e moro só." : " e compartilho a casa com " + others + ".");
        }
    }

    private static final Map<String, Household> BY_RESIDENT = build();
    private ResidentHouseholdCatalog() { }

    private static Map<String, Household> build() {
        Map<String, Household> result = new HashMap<>();
        for (String settlementId : ResidentPopulationCatalog.activeSettlementIds()) {
            List<ResidentPopulationCatalog.Entry> residents = ResidentPopulationCatalog.inSettlement(settlementId);
            int households = SettlementDemographics.householdsForKind(
                    ResidentPopulationCatalog.kindForSettlement(settlementId));
            if (residents.isEmpty() || households <= 0) continue;
            int population = residents.size();
            for (int householdIndex = 0; householdIndex < households; householdIndex++) {
                List<Member> members = new ArrayList<>();
                int centerX = 0, centerZ = 0;
                for (int personIndex = 0; personIndex < population; personIndex++) {
                    HouseholdGrouping.Assignment assignment =
                            HouseholdGrouping.assignment(population, households, personIndex);
                    if (assignment.householdIndex() != householdIndex) continue;
                    ResidentPopulationCatalog.Entry entry = residents.get(personIndex);
                    String role = switch (assignment.memberIndex()) {
                        case 0 -> "responsável pela casa";
                        case 1 -> "co-responsável";
                        case 2 -> "familiar";
                        default -> "aprendiz da família";
                    };
                    members.add(new Member(entry.profile().id(), entry.profile().displayName(),
                            role, assignment.memberIndex()));
                    centerX += entry.offsetX();
                    centerZ += entry.offsetZ();
                }
                if (members.isEmpty()) continue;
                String id = "home_" + settlementId + "_" + String.format(java.util.Locale.ROOT,"%04d",householdIndex+1);
                Household household = new Household(id, settlementId,
                        Math.round((float)centerX / members.size()), Math.round((float)centerZ / members.size()), members);
                for (Member member : members) result.put(member.residentId(), household);
            }
        }
        return Map.copyOf(result);
    }

    public static Household forResident(String residentId) { return BY_RESIDENT.get(residentId); }
    public static int residentCount() { return BY_RESIDENT.size(); }
    public static int householdCount() {
        return (int) BY_RESIDENT.values().stream().map(Household::id).distinct().count();
    }
}