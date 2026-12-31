package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.CrimePolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A ficha de cada jogador com a guarda e os passes de castelo comprados. */
public final class CrimeState extends PersistentState {
    private static final Type<CrimeState> TYPE = new Type<>(CrimeState::new, CrimeState::fromNbt, null);
    private NbtCompound players = new NbtCompound();

    public record Record(String town, int points, List<String> crimes) { }

    public static CrimeState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_crime");
    }

    private NbtCompound entry(UUID player) { return players.getCompound(player.toString()); }

    public Record record(UUID player) {
        NbtCompound saved = entry(player);
        List<String> crimes = new ArrayList<>();
        for (NbtElement element : saved.getList("crimes", NbtElement.STRING_TYPE)) crimes.add(element.asString());
        return new Record(saved.getString("town"), saved.getInt("points"), crimes);
    }

    /** Um nome na ficha, para o cartaz. */
    public void name(UUID player, String name) {
        NbtCompound saved = entry(player);
        saved.putString("name", name);
        put(player, saved);
    }

    /** Quem tem cartaz de procurado numa cidade. */
    public record Wanted(String name, int points) { }

    public List<Wanted> wantedIn(String town) {
        List<Wanted> wanted = new ArrayList<>();
        for (String key : players.getKeys()) {
            NbtCompound saved = players.getCompound(key);
            if (saved.getInt("points") > 0 && town.equals(saved.getString("town")))
                wanted.add(new Wanted(saved.getString("name"), saved.getInt("points")));
        }
        wanted.sort((a, b) -> b.points() - a.points());
        return wanted;
    }

    public void commit(UUID player, String town, CrimePolicy.Crime crime) {
        NbtCompound saved = entry(player);
        NbtList crimes = saved.getList("crimes", NbtElement.STRING_TYPE);
        crimes.add(NbtString.of(crime.label));
        while (crimes.size() > 8) crimes.remove(0);
        saved.putString("town", town);
        saved.putInt("points", CrimePolicy.add(saved.getInt("points"), crime));
        saved.put("crimes", crimes);
        put(player, saved);
    }

    /** Foragido: procurado com o máximo de estrelas na cidade onde foi reconhecido. */
    public void hunted(UUID player, String town) {
        NbtCompound saved = entry(player);
        NbtList crimes = new NbtList();
        crimes.add(NbtString.of(CrimePolicy.Crime.ESCAPE.label));
        saved.putString("town", town);
        saved.putInt("points", CrimePolicy.Crime.ESCAPE.points);
        saved.put("crimes", crimes);
        put(player, saved);
    }

    public void points(UUID player, int points) {
        if (points <= 0) {
            clear(player);
            return;
        }
        NbtCompound saved = entry(player);
        saved.putInt("points", points);
        put(player, saved);
    }

    /** Limpa a ficha; o passe de castelo continua valendo. */
    public void clear(UUID player) {
        NbtCompound saved = entry(player);
        saved.remove("town");
        saved.remove("points");
        saved.remove("crimes");
        put(player, saved);
    }

    /** Conta mais uma entrada registrada na cidade e devolve quantas já foram. */
    public int visit(UUID player, String city) {
        NbtCompound saved = entry(player);
        int visits = saved.getInt("visit_" + city) + 1;
        saved.putInt("visit_" + city, visits);
        put(player, saved);
        return visits;
    }

    public void buyPass(UUID player, String castle, long day) {
        NbtCompound saved = entry(player);
        saved.putLong("pass_" + castle, day);
        put(player, saved);
    }

    public boolean hasPass(UUID player, String castle, long day) {
        NbtCompound saved = entry(player);
        return saved.contains("pass_" + castle) && saved.getLong("pass_" + castle) == day;
    }

    private void put(UUID player, NbtCompound saved) {
        players.put(player.toString(), saved);
        markDirty();
    }

    private static CrimeState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        CrimeState state = new CrimeState();
        state.players = nbt.getCompound("players");
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.put("players", players);
        return nbt;
    }
}
