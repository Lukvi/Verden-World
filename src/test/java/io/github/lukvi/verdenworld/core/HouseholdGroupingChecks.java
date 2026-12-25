package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

public final class HouseholdGroupingChecks {
    public static void main(String[] args) {
        verify(1400, 420);
        verify(100, 32);
        verify(60, 20);
        verify(18, 6);
        System.out.println("HouseholdGroupingChecks: OK");
    }
    private static void verify(int population, int households) {
        int[] sizes = new int[households];
        Set<Integer> people = new HashSet<>();
        for (int i = 0; i < population; i++) {
            var a = HouseholdGrouping.assignment(population, households, i);
            if (a.householdIndex() < 0 || a.householdIndex() >= households) throw new AssertionError("Casa inválida");
            if (a.memberIndex() < 0 || a.memberIndex() >= a.householdSize()) throw new AssertionError("Membro inválido");
            sizes[a.householdIndex()]++;
            people.add(i);
        }
        if (people.size() != population) throw new AssertionError("Moradores perdidos");
        for (int i = 0; i < households; i++) if (sizes[i] != (population / households)
                && sizes[i] != (population / households + 1)) throw new AssertionError("Casa com tamanho inconsistente");
    }
}
