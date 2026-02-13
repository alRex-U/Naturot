package org.alrex.naturot.common.network.packet;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.fml.network.NetworkEvent;
import org.alrex.naturot.common.rotation.EulerRotation;
import org.alrex.naturot.common.rotation.IEulerRotatable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public class MsgChangeRotation{
    public MsgChangeRotation(Collection<Entry> entries) {
        this.entries=entries;
    }
    private final Collection<Entry> entries;

    public static MsgChangeRotation read(PacketBuffer buf) {
        int count=buf.readInt();
        ArrayList<Entry> list=new ArrayList<>(count);
        for(int i=0;i<count;i++){
            list.add(Entry.read(buf));
        }
        return new MsgChangeRotation(list);
    }

    public void write(PacketBuffer buf) {
        buf.writeInt(this.entries.size());
        for(Entry entry: this.entries){
            entry.write(buf);
        }
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier){
        contextSupplier.get().enqueueWork(()->{
            for(Entry entry:this.entries){
                PlayerEntity player=Minecraft.getInstance().player;
                if (player == null)return;
                Entity entity=player.level.getEntity(entry.entityID);
                if (!(entity instanceof IEulerRotatable))continue;
                EulerRotation rotation=((IEulerRotatable) entity).getRotation();
                rotation.setRotationAxis(entry.rotationAxis);
                rotation.setAngularVelocity(entry.angularVelocity);
            }
        });
        contextSupplier.get().setPacketHandled(true);
    }

    public static class Entry{
        private final int entityID;
        private final Vector3f rotationAxis;
        private final float angularVelocity;
        private Entry(int entityID,Vector3f rotationAxis,float angularVelocity){
            this.entityID=entityID;
            this.rotationAxis=rotationAxis;
            this.angularVelocity=angularVelocity;
        }

        public Entry(Entity entity){
            entityID=entity.getId();
            if (entity instanceof IEulerRotatable){
                EulerRotation rotation=((IEulerRotatable) entity).getRotation();
                rotationAxis=rotation.getRotationAxis();
                angularVelocity=rotation.getAngularVelocity();
            }else {
                rotationAxis=Vector3f.XP.copy();
                angularVelocity=0;
            }
        }

        private static Entry read(PacketBuffer buffer){
            return new Entry(
                    buffer.readInt(),
                    new Vector3f(buffer.readFloat(),buffer.readFloat(),buffer.readFloat()),
                    buffer.readFloat()
            );
        }
        private void write(PacketBuffer buf) {
            buf.writeInt(this.entityID);
            buf.writeFloat(this.rotationAxis.x());
            buf.writeFloat(this.rotationAxis.y());
            buf.writeFloat(this.rotationAxis.z());
            buf.writeFloat(this.angularVelocity);
        }

        public int getEntityID() {
            return entityID;
        }
    }
}
