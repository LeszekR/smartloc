package smartloc.truckphone.netGsmComm.model.packet;

import java.util.List;

public class CompositePacketToServer extends CompositePacket<PacketToServer> {

    public CompositePacketToServer(List<PacketToServer> packets) {
        super(packets);
    }

    public CompositePacketToServer(PacketToServer... packetsArgs) {
        super(packetsArgs);
    }
}
