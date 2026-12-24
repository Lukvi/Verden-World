package io.github.lukvi.verdenworld.core;
import java.math.BigInteger;
/** Bounded Minecraft gameplay effects; coefficients are not Tome canon. */
public final class CharacterAttributePolicy {
 private CharacterAttributePolicy() {}
 private static int points(BigInteger value,int cap){if(value==null||value.signum()<=0)return 0;return value.min(BigInteger.valueOf(cap)).intValue();}
 public static double strengthDamageBonus(BigInteger p){return points(p,50)*0.01D;}
 public static double dexterityAttackSpeedBonus(BigInteger p){return points(p,50)*0.005D;}
 public static double vitalityHealthBonus(BigInteger p){return points(p,80)*0.5D;}
 public static double intelligenceMagicDamageBonus(BigInteger p){return points(p,50)*0.005D;}
 public static int effectiveAuraCost(int base,BigInteger p){if(base<=0)return 0;return Math.max(1,(int)Math.ceil(base*(1.0D-intelligenceMagicDamageBonus(p))));}
 public static int auraRegenerationInterval(BigInteger p){return Math.max(40,80-points(p,40));}
 public static int spiritMaximumAuraBonus(BigInteger p){return points(p,50)*2;}
 public static double agilityMovementSpeedBonus(BigInteger p){return points(p,50)*0.005D;}
 public static int charismaAffinityBonus(BigInteger p){return Math.min(3,points(p,30)/10);}
 public static float scaleMagicDamage(float base,BigInteger p){if(!Float.isFinite(base)||base<=0.0F)return 0.0F;return (float)Math.max(0.0D,Math.round(base*(1.0D+intelligenceMagicDamageBonus(p))));}
}