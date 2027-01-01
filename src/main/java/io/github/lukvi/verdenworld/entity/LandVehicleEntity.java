package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.core.CartTowPolicy;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Veículo terrestre puxado. Continua sendo um ChestBoatEntity para preservar o baú salvo, a guia e o
 * serviço de transporte, mas no servidor a movimentação é terrestre: gravidade, atrito e reboque.
 */
public abstract class LandVehicleEntity extends ChestBoatEntity {
    private static final TrackedData<Boolean> LOADED =
            DataTracker.registerData(LandVehicleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private double fallSpeed;
    private static final TrackedData<Boolean> VOYAGE =
            DataTracker.registerData(LandVehicleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** Quatro lugares dentro da cabine durante uma viagem: x para os lados, z para a frente. */
    private static final double[][] SEATS = {{0.32, 0.25}, {-0.32, 0.25}, {0.32, -0.45}, {-0.32, -0.45}};

    private float wheelAngle;
    private float previousWheelAngle;

    protected LandVehicleEntity(EntityType<? extends BoatEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(LOADED, false);
        builder.add(VOYAGE, false);
    }

    @Override
    public void tick() {
        Vec3d start = getPos();
        float startYaw = getYaw();
        setVelocity(Vec3d.ZERO);
        // Mantém dano, guia, passageiros e interpolação do cliente.
        super.tick();
        if (isRemoved()) return;
        if (getWorld().isClient) {
            rollWheels();
            return;
        }
        setPosition(start.x, start.y, start.z);
        setYaw(startYaw);
        if (!dataTracker.get(VOYAGE)) driveOnLand();
        if (age % 20 == 0) dataTracker.set(LOADED, !isEmpty());
    }

    private void driveOnLand() {
        fallSpeed = isTouchingWater() ? 0.02 : Math.max(-1.0, fallSpeed - 0.08);
        double dx = 0, dz = 0;
        Entity puller = getLeashHolder();
        if (puller != null && puller.getWorld() == getWorld()) {
            CartTowPolicy.Step step = CartTowPolicy.follow(puller.getX() - getX(), puller.getZ() - getZ(), hitchDistance());
            if (step != null) {
                dx = step.dx();
                dz = step.dz();
                setYaw(step.yaw());
            }
        }
        move(MovementType.SELF, new Vec3d(dx, fallSpeed, dz));
        if (isOnGround()) fallSpeed = 0;
        setVelocity(Vec3d.ZERO);
    }

    private void rollWheels() {
        previousWheelAngle = wheelAngle;
        double dx = getX() - prevX, dz = getZ() - prevZ;
        float radians = getYaw() * MathHelper.RADIANS_PER_DEGREE;
        double forward = -dx * MathHelper.sin(radians) + dz * MathHelper.cos(radians);
        wheelAngle += (float) (forward / wheelRadius());
    }

    public float getWheelAngle(float tickDelta) {
        return MathHelper.lerp(tickDelta, previousWheelAngle, wheelAngle);
    }

    public boolean isLoaded() {
        return dataTracker.get(LOADED);
    }

    /** O barco engole bichos que encostam; o cavalo que puxa precisa ficar do lado de fora. */
    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return !(passenger instanceof AbstractHorseEntity) && super.canAddPassenger(passenger);
    }

    /** Em viagem guiada, quem posiciona o veículo é o VoyageService. */
    public void setOnVoyage() {
        dataTracker.set(VOYAGE, true);
    }

    @Override
    protected int getMaxPassengers() {
        return dataTracker.get(VOYAGE) ? SEATS.length : super.getMaxPassengers();
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, net.minecraft.entity.EntityDimensions dimensions,
                                              float scaleFactor) {
        if (!dataTracker.get(VOYAGE)) return super.getPassengerAttachmentPos(passenger, dimensions, scaleFactor);
        double[] seat = SEATS[Math.max(0, getPassengerList().indexOf(passenger)) % SEATS.length];
        return new Vec3d(seat[0], 0.45, seat[1]).rotateY(-getYaw() * MathHelper.RADIANS_PER_DEGREE);
    }

    /** Passageiros vão de carona: quem conduz é o cavalo, não as teclas do barco. */
    @Override
    public LivingEntity getControllingPassenger() {
        return null;
    }

    /** Sobe degraus de um bloco, como um cavalo. */
    @Override
    public float getStepHeight() {
        return 1.0F;
    }

    /** Distância entre o centro do veículo e o de quem puxa. */
    protected abstract double hitchDistance();

    /** Raio das rodas em blocos, para girarem no ritmo do chão. */
    protected abstract float wheelRadius();
}
