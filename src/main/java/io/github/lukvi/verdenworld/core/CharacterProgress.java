package io.github.lukvi.verdenworld.core;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** Progressão geral ilimitada, independente do XP vanilla e das maestrias de atividades. */
public final class CharacterProgress {
    public enum Attribute {
        STRENGTH("Força","FOR","Dano corpo a corpo +1% por ponto (máx. +50%)"),
        DEXTERITY("Destreza","DES","Velocidade de ataque +0,5% por ponto (máx. +25%)"),
        VITALITY("Vitalidade","VIT","Vida máxima +0,5 por ponto (máx. +40)"),
        INTELLIGENCE("Inteligência","INT","Magia +0,5% dano e -0,5% custo de Aura por ponto"),
        WISDOM("Sabedoria","SAB","Regenera Aura mais rápido: -1 tick por ponto (mín. 40)"),
        SPIRIT("Espírito","ESP","Aura máxima +2 por ponto (máx. +100)"),
        AGILITY("Agilidade","AGI","Velocidade de movimento +0,5% por ponto (máx. +25%)"),
        CHARISMA("Carisma","CAR","Afinidade diária +1 a cada 10 pontos (máx. +3)");
        private final String displayName, abbreviation, description;
        Attribute(String displayName,String abbreviation,String description) {
            this.displayName=displayName; this.abbreviation=abbreviation; this.description=description;
        }
        public String displayName(){return displayName;}
        public String abbreviation(){return abbreviation;}
        public String description(){return description;}
    }
    private static final BigInteger HUNDRED=BigInteger.valueOf(100);
    private static final CharacterProgress EMPTY=new CharacterProgress(BigInteger.ZERO,Map.of());
    private final BigInteger experience;
    private final Map<Attribute,BigInteger> attributes;
    private CharacterProgress(BigInteger experience,Map<Attribute,BigInteger> values) {
        this.experience=Objects.requireNonNull(experience,"experience");
        if(experience.signum()<0) throw new IllegalArgumentException("XP não pode ser negativo");
        EnumMap<Attribute,BigInteger> copy=new EnumMap<>(Attribute.class);
        for(Attribute a:Attribute.values()){
            BigInteger v=values.getOrDefault(a,BigInteger.ZERO);
            if(v==null||v.signum()<0) throw new IllegalArgumentException("Atributo inválido: "+a);
            copy.put(a,v);
        }
        this.attributes=Collections.unmodifiableMap(copy);
    }
    public static CharacterProgress empty(){return EMPTY;}
    public static CharacterProgress restore(String xp,Map<Attribute,BigInteger> values){
        BigInteger parsed;
        try{parsed=new BigInteger(xp==null||xp.isBlank()?"0":xp);}catch(NumberFormatException ex){parsed=BigInteger.ZERO;}
        return new CharacterProgress(parsed.signum()<0?BigInteger.ZERO:parsed,values==null?Map.of():values);
    }
    public BigInteger experience(){return experience;}
    /** Level N starts at 100*(N-1)^2 XP. BigInteger keeps the curve unbounded. */
    public BigInteger level(){return experience.divide(HUNDRED).sqrt().add(BigInteger.ONE);}
    public BigInteger attribute(Attribute a){return attributes.get(Objects.requireNonNull(a));}
    public Map<Attribute,BigInteger> attributes(){return attributes;}
    public BigInteger allocatedPoints(){return attributes.values().stream().reduce(BigInteger.ZERO,BigInteger::add);}
    public BigInteger availablePoints(){return level().subtract(BigInteger.ONE).subtract(allocatedPoints()).max(BigInteger.ZERO);}
    public BigInteger experienceAtCurrentLevel(){
        BigInteger n=level().subtract(BigInteger.ONE);return n.multiply(n).multiply(HUNDRED);
    }
    public BigInteger experienceForNextLevel(){BigInteger n=level();return n.multiply(n).multiply(HUNDRED);}
    public BigInteger experienceIntoLevel(){return experience.subtract(experienceAtCurrentLevel()).max(BigInteger.ZERO);}
    public BigInteger experienceRequiredForLevel(){return experienceForNextLevel().subtract(experienceAtCurrentLevel()).max(BigInteger.ONE);}
    public double progressToNextLevel(){
        return new BigDecimal(experienceIntoLevel()).divide(new BigDecimal(experienceRequiredForLevel()),8,RoundingMode.DOWN).doubleValue();
    }
    public CharacterProgress addingExperience(long amount){
        if(amount<0)throw new IllegalArgumentException("XP negativo");
        return addingExperience(BigInteger.valueOf(amount));
    }
    /** Permite registrar XP sem limite de long, mantendo a progressão realmente ilimitada. */
    public CharacterProgress addingExperience(BigInteger amount){
        Objects.requireNonNull(amount,"amount");
        if(amount.signum()<0)throw new IllegalArgumentException("XP negativo");
        return amount.signum()==0?this:new CharacterProgress(experience.add(amount),attributes);
    }
    public CharacterProgress allocating(Attribute a,int amount){
        Objects.requireNonNull(a);if(amount<=0)throw new IllegalArgumentException("Quantidade inválida");
        BigInteger cost=BigInteger.valueOf(amount);if(availablePoints().compareTo(cost)<0)throw new IllegalStateException("Pontos insuficientes");
        EnumMap<Attribute,BigInteger> next=new EnumMap<>(Attribute.class);next.putAll(attributes);next.put(a,next.get(a).add(cost));
        return new CharacterProgress(experience,next);
    }
    /** Devolve todos os pontos gastos sem remover XP, nível ou histórico. */
    public CharacterProgress resettingAttributes(){return allocatedPoints().signum()==0?this:new CharacterProgress(experience,Map.of());}
}