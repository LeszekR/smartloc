package smartloc.truckphone.netGsmComm.model.packet;

import java.util.List;

public class CompositePacketFromServer extends CompositePacket<PacketFromServer> {

    public CompositePacketFromServer(List<PacketFromServer> packets) {
        super(packets);
    }

    public CompositePacketFromServer(PacketFromServer... packetsArgs) {
        super(packetsArgs);
    }
}
