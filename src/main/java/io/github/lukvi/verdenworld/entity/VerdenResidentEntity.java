package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import io.github.lukvi.verdenworld.event.ResidentConversationService;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

/**
 * Habitante de Verden: mantém a IA social, agenda e navegação base de um aldeão,
 * mas recebe renderização de jogador, skin individual e perfil próprio.
 */
public final class VerdenResidentEntity extends VillagerEntity {
    private static final TrackedData<String> PROFILE_ID = DataTracker.registerData(
            VerdenResidentEntity.class, TrackedDataHandlerRegistry.STRING);

    public VerdenResidentEntity(EntityType<? extends VillagerEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(PROFILE_ID, ResidentProfile.AMALIA.id());
    }

    public void assignProfile(ResidentProfile profile) {
        dataTracker.set(PROFILE_ID, profile.id());
        setCustomName(net.minecraft.text.Text.literal(profile.displayName()));
        setCustomNameVisible(true);
        setPersistent();
    }

    public String getProfileId() {
        return dataTracker.get(PROFILE_ID);
    }

    public ResidentProfile getResidentProfile() {
        return ResidentProfile.byId(getProfileId());
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!getWorld().isClient && player instanceof ServerPlayerEntity serverPlayer) {
            ResidentConversationService.begin(serverPlayer, this);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("verden_resident_profile", getProfileId());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("verden_resident_profile")) {
            dataTracker.set(PROFILE_ID, nbt.getString("verden_resident_profile"));
        }
    }
}
