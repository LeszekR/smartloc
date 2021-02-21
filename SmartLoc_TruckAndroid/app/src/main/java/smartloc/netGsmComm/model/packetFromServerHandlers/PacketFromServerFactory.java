package smartloc.netGsmComm.model.packetFromServerHandlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.exceptions.EProdException;
import smartloc.exceptions.MException;
import smartloc.netGsmComm.model.SendStorage;
import smartloc.netGsmComm.model.packet.EPacketFromServer;
import smartloc.netGsmComm.model.packet.PacketFormat;
import smartloc.netGsmComm.model.packet.PacketFromServer;
import smartloc.netGsmComm.model.packet.PacketUtil;


@Singleton
public class PacketFromServerFactory {


    private final String TAG = getClass().getSimpleName();

    private final SendStorage sendStorage;
    private final PacketFromServerBox packetFromServerBox;
    private final PacketUtil packetUtil;

    // CONSTRUCTOR
    // ==============================================================================================
    @Inject
    public PacketFromServerFactory(
            @NonNull SendStorage sendStorage,
            @NonNull PacketFromServerBox packetFromServerBox,
            @NonNull PacketUtil packetUtil) {

        this.sendStorage = sendStorage;
        this.packetFromServerBox = packetFromServerBox;
        this.packetUtil = packetUtil;
    }


    // PUBLIC
    // ==============================================================================================
    public PacketFromServer get(@NonNull String sendableString) {

        if (sendableString.isEmpty())
            throw MException.get(EProdException.PACKET_STRING_EMPTY, TAG);

        char firstChar = sendableString.charAt(0);

        PacketFromServer packet = new PacketFromServer(
                sendStorage.takeNextInternalPacketID(),
                packetFromServerBox.ofSymbol(firstChar));
//        Packet packet = new Packet(
//                sendStorage.takeNextInternalPacketID(),
//                true,
//                packetFromServerBox.ofSymbol(firstChar),
//                null);

        // payload
        List<String> vars = new ArrayList<>();
        Collections.addAll(vars,
                sendableString
                        .substring(1)
                        .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
        packet.setVars(vars);

        return packet;
    }

    public PacketFromServer get(EPacketFromServer ePacketFromServer, List<String> vars) {
        PacketFromServer packet = new PacketFromServer(
                sendStorage.takeNextInternalPacketID(),
                ePacketFromServer);
        packet.setVars(vars);
        return packet;
    }

    public PacketFromServer get(EPacketFromServer ePacketFromServer, String... vars) {
        PacketFromServer packet = new PacketFromServer(
                sendStorage.takeNextInternalPacketID(),
                ePacketFromServer);
        packetUtil.addVars(packet, vars);
        return packet;
    }

//    public Packet getCompositeTo(EPacketToServer ePacketToServer, List<String> vars) {
//        Packet packet = new Packet(
//                sendStorage.takeNextInternalPacketID(),
//                false,
//                null,
//                ePacketToServer);
//        packet.setVars(vars);
//        return packet;
//    }
}
