package io.github.lukvi.verdenworld.core;
import java.util.HashSet;
import java.util.Set;
public final class ResidentWorkCatalogChecks {
 public static void main(String[] args) {
  if (ResidentWorkCatalog.size()!=100 || ResidentWorkCatalog.occupationCount()!=20) throw new AssertionError("Esperadas 100 ações em 20 ofícios");
  Set<String> ids=new HashSet<>();
  for (var a:ResidentWorkCatalog.all()) {
   if (a.action().isBlank() || a.destination().isBlank() || a.phase()<0 || a.phase()>4) throw new AssertionError("Ação inválida");
   if (!ids.add(a.occupation()+"|"+a.phase())) throw new AssertionError("Ação duplicada");
  }
  for (var a:ResidentWorkCatalog.all()) if (ResidentWorkCatalog.activityFor(a.occupation(),a.phase())==null) throw new AssertionError("Índice incompleto");
  System.out.println("100 atividades profissionais verificadas.");
 }
}