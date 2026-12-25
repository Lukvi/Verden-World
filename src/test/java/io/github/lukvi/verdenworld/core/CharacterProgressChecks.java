package io.github.lukvi.verdenworld.core;
import java.math.BigInteger;
public final class CharacterProgressChecks {
 public static void main(String[] args) {
  CharacterProgress p=CharacterProgress.empty();
  check(p.level().equals(BigInteger.ONE),"level 1 inicial");
  p=p.addingExperience(99);check(p.level().equals(BigInteger.ONE),"99 XP não sobe");
  p=p.addingExperience(1);check(p.level().equals(BigInteger.TWO),"100 XP sobe para 2");
  check(p.availablePoints().equals(BigInteger.ONE),"um ponto por nível conquistado");
  p=p.allocating(CharacterProgress.Attribute.STRENGTH,1);
  check(p.availablePoints().signum()==0,"ponto gasto");
  boolean rejected=false;try{p.allocating(CharacterProgress.Attribute.VITALITY,1);}catch(IllegalStateException ex){rejected=true;}
  check(rejected,"não gasta pontos inexistentes");
  p=p.addingExperience(300);check(p.level().equals(BigInteger.valueOf(3)),"400 XP sobe para 3");
  CharacterProgress reset=p.resettingAttributes();
  check(reset.attribute(CharacterProgress.Attribute.STRENGTH).signum()==0,"respec limpa atributo");
  check(reset.availablePoints().equals(BigInteger.valueOf(2)),"respec devolve pontos");
  check(reset.experience().equals(p.experience())&&reset.level().equals(p.level()),"respec preserva XP/nível");
  BigInteger huge=BigInteger.TEN.pow(180);
  CharacterProgress high=CharacterProgress.empty().addingExperience(huge);
  check(high.level().compareTo(BigInteger.valueOf(100))>0,"nível ultrapassa 100");
  check(CharacterProgress.restore(huge.toString(),high.attributes()).level().equals(high.level()),"save restaura nível alto");
  boolean negative=false;try{p.addingExperience(-1);}catch(IllegalArgumentException ex){negative=true;}
  check(negative,"XP negativo rejeitado");
  System.out.println("CharacterProgressChecks: progressão ilimitada e atributos livres OK.");
 }
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}