package smartloc.truckphone.netGsmComm.model.packet;

import androidx.annotation.Nullable;

public class PacketToServer extends Packet {

    public PacketToServer(int internalPacketID, @Nullable EPacketToServer typeToServer) {
        super(internalPacketID, false, null, typeToServer);
    }
}
