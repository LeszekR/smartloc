package smartloc.truckphone.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.Getter;


public abstract class CompositePacket<T extends Packet> {

    @Getter protected final List<T> packets;

    protected CompositePacket(List<T> packets) {
        this.packets = packets;
    }

    @SafeVarargs
    protected CompositePacket(T... packetsArgs) {
        packets = new ArrayList<>();
        Collections.addAll(packets, packetsArgs);
    }
}
