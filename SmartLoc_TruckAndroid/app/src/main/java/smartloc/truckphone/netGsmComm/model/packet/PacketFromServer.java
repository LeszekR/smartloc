package smartloc.truckphone.netGsmComm.model.packet;

import androidx.annotation.Nullable;

public class PacketFromServer extends Packet {

    public PacketFromServer(int internalPacketID, @Nullable EPacketFromServer typeFromServer) {
        super(internalPacketID, true, typeFromServer, null);
    }
}
