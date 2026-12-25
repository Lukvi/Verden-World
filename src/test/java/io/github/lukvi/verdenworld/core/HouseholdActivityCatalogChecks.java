package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

public final class HouseholdActivityCatalogChecks {
    public static void main(String[] args) {
        if(HouseholdActivityCatalog.size()!=100) throw new AssertionError("Esperadas 100 tarefas domésticas");
        Set<String> keys=new HashSet<>();
        for(var a:HouseholdActivityCatalog.all()) {
            if(a.action().isBlank() || a.rotation()<0 || a.rotation()>4) throw new AssertionError("Tarefa inválida");
            if(!keys.add(a.occupation()+"|"+a.rotation())) throw new AssertionError("Tarefa duplicada");
            if(HouseholdActivityCatalog.forResident(a.occupation(),0,0)==null) throw new AssertionError("Índice incompleto");
        }
        System.out.println("HouseholdActivityCatalogChecks: OK");
    }
}
