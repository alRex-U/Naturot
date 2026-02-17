package com.alrex.naturot.common.network.packet;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;
import com.alrex.naturot.common.rotation.EulerRotation;
import com.alrex.naturot.common.rotation.IEulerRotatable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;

public class MsgChangeRotation{
    public MsgChangeRotation(Collection<Entry> entries) {
        this.entries=entries;
    }
    private final Collection<Entry> entries;

    public static MsgChangeRotation read(FriendlyByteBuf buf) {
        int count=buf.readInt();
        ArrayList<Entry> list=new ArrayList<>(count);
        for(int i=0;i<count;i++){
            list.add(Entry.read(buf));
        }
        return new MsgChangeRotation(list);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(this.entries.size());
        for(Entry entry: this.entries){
            entry.write(buf);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void handle(Supplier<NetworkEvent.Context> contextSupplier){
        contextSupplier.get().enqueueWork(()->{
            for(Entry entry:this.entries){
                var player=Minecraft.getInstance().player;
                if (player == null)return;
                Entity entity=player.level().getEntity(entry.entityID);
                if (!(entity instanceof IEulerRotatable rotatable))continue;
                EulerRotation rotation=rotatable.getRotation();
                if (rotation != null){
                    rotation.setRotation(entry.rotationAxis, entry.angularVelocity);
                }
            }
        });
        contextSupplier.get().setPacketHandled(true);
    }

    public static class Entry{
        private final int entityID;
        private final Vec3 rotationAxis;
        private final float angularVelocity;
        public Entry(int entityID, Vec3 rotationAxis, float angularVelocity){
            this.entityID=entityID;
            this.rotationAxis=rotationAxis;
            this.angularVelocity=angularVelocity;
        }

        public Entry(Entity entity, Vec3 rotationAxis, float angularVelocity){
            this.entityID=entity.getId();
            this.rotationAxis=rotationAxis;
            this.angularVelocity=angularVelocity;
        }

        private static Entry read(FriendlyByteBuf buffer){
            return new Entry(
                    buffer.readInt(),
                    new Vec3(buffer.readFloat(),buffer.readFloat(),buffer.readFloat()),
                    buffer.readFloat()
            );
        }
        private void write(FriendlyByteBuf buf) {
            buf.writeInt(this.entityID);
            buf.writeFloat((float) this.rotationAxis.x());
            buf.writeFloat((float) this.rotationAxis.y());
            buf.writeFloat((float) this.rotationAxis.z());
            buf.writeFloat(this.angularVelocity);
        }

        public int getEntityID() {
            return entityID;
        }
    }
}
