package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PropertyPolicy;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.player.PropertyState;
import io.github.lukvi.verdenworld.world.RealEstate;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Venda de casas e lotes, a viagem até eles e a proteção do que é de cada um. */
public final class PropertyService {
    /** Prefixos dos pedidos que chegam pelo diário. */
    public static final String BUY = "imovel:comprar:", GO = "imovel:ir:";
    /** Quão longe da borda de um lugar ainda se negocia com ele. */
    private static final int MARGIN = 120;

    private PropertyService() { }

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> allowed(world, player, pos));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            // Nem abrir o que está dentro, nem encostar um bloco de fora para dentro.
            if (allowed(world, player, hit.getBlockPos())
                    && (player.getStackInHand(hand).isEmpty() || allowed(world, player, hit.getBlockPos().offset(hit.getSide()))))
                return ActionResult.PASS;
            return ActionResult.FAIL;
        });
    }

    private static boolean allowed(World world, PlayerEntity player, BlockPos pos) {
        if (!(world instanceof ServerWorld server) || server.getRegistryKey() != World.OVERWORLD) return true;
        PropertyState.Property property = PropertyState.get(server).at(pos);
        if (property == null || property.owner().equals(player.getUuid())
                || player.isCreative() && player.hasPermissionLevel(2)) return true;
        player.sendMessage(Text.literal("Isto é propriedade de " + property.ownerName() + "."), true);
        return false;
    }

    private static boolean inVerden(ServerWorld world) {
        return world.getRegistryKey() == World.OVERWORLD
                && world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator;
    }

    /** O lugar onde o jogador está, se ali houver algo à venda. */
    private static Location market(ServerPlayerEntity player) {
        if (!inVerden(player.getServerWorld())) return null;
        Location best = null;
        double nearest = Double.MAX_VALUE;
        for (Location location : VerdenWorldMod.terrain().locations) {
            if (location.pending || !(location.isSettlement() || "intersecao_rios".equals(location.id))) continue;
            double distance = Math.hypot(location.x - player.getX(), location.z - player.getZ());
            if (distance <= RealEstate.radius(location) + MARGIN && distance < nearest) {
                nearest = distance;
                best = location;
            }
        }
        return best;
    }

    private static int price(ServerPlayerEntity player, Location location, RealEstate.Offer offer) {
        return PropertyPolicy.price(offer.kind(), location.isCapital(),
                PlayerProgressState.get(player.getServerWorld()).regionalReputation(player.getUuid(), location.region));
    }

    /** Preenche a aba de imóveis do diário: o que se vende aqui e o que já é do jogador. */
    static void describe(ServerPlayerEntity player, NbtCompound data) {
        PropertyState state = PropertyState.get(player.getServerWorld());
        NbtList rows = new NbtList();
        Location here = market(player);
        data.putString("estate_place", here == null ? "" : here.name);
        if (here != null)
            for (RealEstate.Offer offer : RealEstate.offers(VerdenWorldMod.terrain(), here)) {
                if (state.byId(offer.id()) != null) continue;
                int cost = price(player, here, offer);
                int dx = offer.doorX() - here.x, dz = offer.doorZ() - here.z;
                rows.add(row(BUY + offer.id(), offer.kind().title + " · " + Math.round(Math.hypot(dx, dz)) + " m "
                        + PropertyPolicy.direction(dx, dz) + " do centro", cost + " Mønters", false));
            }
        for (PropertyState.Property property : state.ownedBy(player.getUuid())) {
            Location location = VerdenWorldMod.terrain().byId.get(property.settlement());
            rows.add(row(GO + property.id(), property.kind() + " em "
                            + (location == null ? property.settlement() : location.name),
                    property.doorX() + ", " + property.doorZ(), true));
        }
        data.put("estate", rows);
    }

    private static NbtCompound row(String request, String text, String info, boolean owned) {
        NbtCompound row = new NbtCompound();
        row.putString("request", request);
        row.putString("text", text);
        row.putString("info", info);
        row.putBoolean("owned", owned);
        return row;
    }

    static void buy(ServerPlayerEntity player, String id) {
        ServerWorld world = player.getServerWorld();
        Location here = market(player);
        RealEstate.Offer offer = here == null ? null : RealEstate.offers(VerdenWorldMod.terrain(), here).stream()
                .filter(o -> o.id().equals(id)).findFirst().orElse(null);
        PropertyState state = PropertyState.get(world);
        if (offer == null || state.byId(id) != null) {
            tell(player, "Isso não está mais à venda.");
            return;
        }
        boolean lot = offer.kind() == PropertyPolicy.Kind.LOT;
        if (state.ownedBy(player.getUuid()).stream().anyMatch(p -> p.settlement().equals(here.id)
                && p.kind().equals(PropertyPolicy.Kind.LOT.title) == lot)) {
            tell(player, "Você já tem " + (lot ? "um lote" : "uma casa") + " em " + here.name + ".");
            return;
        }
        int cost = player.isCreative() ? 0 : price(player, here, offer);
        if (FastTravelService.money(player) < cost) {
            tell(player, "Custa " + cost + " Mønters.");
            return;
        }
        for (int cx = offer.minX() >> 4; cx <= offer.maxX() >> 4; cx++)
            for (int cz = offer.minZ() - 1 >> 4; cz <= offer.maxZ() >> 4; cz++) world.getChunk(cx, cz);
        if (lot && !untouched(world, offer)) {
            tell(player, "Alguém já construiu nesse terreno. Escolha outro.");
            return;
        }
        if (cost > 0) FastTravelService.pay(player, cost);
        String name = player.getGameProfile().getName();
        int top = offer.base() + (lot ? 40 : offer.floors() * 4 + 8);
        state.add(new PropertyState.Property(id, player.getUuid(), name, here.id, offer.kind().title,
                offer.minX() - (lot ? 0 : 1), offer.base() - 6, offer.minZ() - (lot ? 0 : 1),
                offer.maxX() + (lot ? 0 : 1), top, offer.maxZ() + (lot ? 0 : 1),
                offer.doorX(), offer.base(), offer.doorZ()));
        if (lot) mark(world, offer, name);
        tell(player, (lot ? "O lote é seu. " : "A casa é sua. ") + "Ela fica em " + offer.doorX() + ", "
                + offer.doorZ() + "; o posto da diligência leva até lá."
                + (lot ? "" : " Com uma tabuleta de taverna no chão, ela vira a sua taverna."));
    }

    /** Só terra e mato: nada do que alguém tenha construído. */
    private static boolean untouched(ServerWorld world, RealEstate.Offer offer) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int x = offer.minX(); x <= offer.maxX(); x++)
            for (int z = offer.minZ(); z <= offer.maxZ(); z++) {
                int surface = VerdenWorldMod.terrain().surfaceY(x, z);
                BlockState ground = world.getBlockState(pos.set(x, surface, z));
                if (!(ground.isIn(BlockTags.DIRT) || ground.isIn(BlockTags.SAND)
                        || ground.isIn(BlockTags.BASE_STONE_OVERWORLD) || ground.isIn(BlockTags.TERRACOTTA)
                        || ground.isOf(Blocks.GRAVEL) || ground.isOf(Blocks.SNOW_BLOCK))) return false;
                for (int y = surface + 1; y <= surface + 16; y++)
                    if (!wild(world.getBlockState(pos.set(x, y, z)))) return false;
            }
        return true;
    }

    private static boolean wild(BlockState state) {
        return state.isAir() || state.isReplaceable() || state.isIn(BlockTags.LEAVES) || state.isIn(BlockTags.LOGS)
                || state.isIn(BlockTags.FLOWERS) || state.isIn(BlockTags.SAPLINGS) || state.isOf(Blocks.SNOW);
    }

    /** Limpa o mato e finca os marcos e a placa do lote. */
    private static void mark(ServerWorld world, RealEstate.Offer offer, String owner) {
        for (int x = offer.minX(); x <= offer.maxX(); x++)
            for (int z = offer.minZ(); z <= offer.maxZ(); z++)
                for (int y = VerdenWorldMod.terrain().surfaceY(x, z) + 1; y <= offer.base() + 15; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = world.getBlockState(pos);
                    if (!state.isAir() && wild(state)) world.setBlockState(pos, Blocks.AIR.getDefaultState());
                }
        for (int x : new int[]{offer.minX(), offer.maxX()})
            for (int z : new int[]{offer.minZ(), offer.maxZ()}) {
                BlockPos post = standing(world, x, z);
                world.setBlockState(post, Blocks.OAK_FENCE.getDefaultState());
                world.setBlockState(post.up(), Blocks.LANTERN.getDefaultState());
            }
        BlockPos sign = standing(world, offer.doorX(), offer.minZ());
        // Placa voltada para o norte, para quem chega pela frente do lote.
        world.setBlockState(sign, Blocks.OAK_SIGN.getDefaultState()
                .with(net.minecraft.block.SignBlock.ROTATION, 8));
        if (world.getBlockEntity(sign) instanceof SignBlockEntity board) {
            board.setText(new SignText().withMessage(1, Text.literal("Lote de"))
                    .withMessage(2, Text.literal(owner)), true);
            board.markDirty();
        }
    }

    private static BlockPos standing(ServerWorld world, int x, int z) {
        return new BlockPos(x, VerdenWorldMod.terrain().surfaceY(x, z) + 1, z);
    }

    static void go(ServerPlayerEntity player, String id) {
        PropertyState.Property property = PropertyState.get(player.getServerWorld()).byId(id);
        if (property == null || !property.owner().equals(player.getUuid())) return;
        ServerWorld world = player.getServerWorld();
        FastTravelService.travelTo(player, "sua propriedade", property.doorX(), property.doorZ(), () -> {
            world.getChunk(property.doorX() >> 4, property.doorZ() >> 4);
            BlockPos door = new BlockPos(property.doorX(), property.doorY(), property.doorZ());
            if (world.getBlockState(door).getCollisionShape(world, door).isEmpty()
                    && world.getBlockState(door.up()).getCollisionShape(world, door.up()).isEmpty()
                    && !world.getBlockState(door.down()).getCollisionShape(world, door.down()).isEmpty()) return door;
            return new BlockPos(door.getX(),
                    world.getTopY(Heightmap.Type.MOTION_BLOCKING, door.getX(), door.getZ()), door.getZ());
        });
    }

    private static void tell(ServerPlayerEntity player, String message) {
        player.sendMessage(Text.literal(message), false);
    }
}
