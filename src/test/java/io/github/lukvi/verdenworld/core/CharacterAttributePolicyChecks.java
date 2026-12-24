package io.github.lukvi.verdenworld.core;
import java.math.BigInteger;
public final class CharacterAttributePolicyChecks {
 public static void main(String[] args){
  check(CharacterAttributePolicy.strengthDamageBonus(BigInteger.TEN)==0.10D,"strength");
  check(CharacterAttributePolicy.strengthDamageBonus(BigInteger.valueOf(5000))==0.50D,"strength cap");
  check(CharacterAttributePolicy.dexterityAttackSpeedBonus(BigInteger.valueOf(20))==0.10D,"dexterity");
  check(CharacterAttributePolicy.vitalityHealthBonus(BigInteger.valueOf(80))==40.0D,"vitality cap");
  check(CharacterAttributePolicy.intelligenceMagicDamageBonus(BigInteger.valueOf(100))==0.25D,"intelligence cap");
  check(CharacterAttributePolicy.effectiveAuraCost(20,BigInteger.valueOf(50))==15,"Aura discount");
  check(CharacterAttributePolicy.effectiveAuraCost(1,BigInteger.valueOf(50))==1,"Aura minimum");
  check(CharacterAttributePolicy.auraRegenerationInterval(BigInteger.ZERO)==80,"base regeneration");
  check(CharacterAttributePolicy.auraRegenerationInterval(BigInteger.valueOf(100))==40,"regeneration floor");
  check(CharacterAttributePolicy.spiritMaximumAuraBonus(BigInteger.valueOf(100))==100,"Spirit cap");
  check(CharacterAttributePolicy.agilityMovementSpeedBonus(BigInteger.valueOf(50))==0.25D,"Agility cap");
  check(CharacterAttributePolicy.charismaAffinityBonus(BigInteger.valueOf(29))==2,"Charisma steps");
  check(CharacterAttributePolicy.charismaAffinityBonus(BigInteger.valueOf(300))==3,"Charisma cap");
  check(CharacterAttributePolicy.scaleMagicDamage(10.0F,BigInteger.valueOf(20))==11.0F,"spell damage");
  check(CharacterAttributePolicy.scaleMagicDamage(Float.NaN,BigInteger.TEN)==0.0F,"invalid damage");
  System.out.println("CharacterAttributePolicyChecks: OK");
 }
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}