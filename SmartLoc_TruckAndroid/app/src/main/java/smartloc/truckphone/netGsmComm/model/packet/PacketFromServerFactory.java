package smartloc.truckphone.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckphone.exceptions.EProdException;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.netGsmComm.model.SendStorage;


@Singleton
public class PacketFromServerFactory {


    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final SendStorage sendStorage;
    private final PacketToServerUtil packetToServerUtil;


    @Inject
    public PacketFromServerFactory(
            @NonNull SendStorage sendStorage,
            @NonNull PacketToServerUtil packetToServerUtil) {

        this.sendStorage = sendStorage;
        this.packetToServerUtil = packetToServerUtil;
    }

    public PacketFromServer get(@NonNull String sendableString) {

        if (sendableString.isEmpty())
            throw MException.get(EProdException.PACKET_STRING_EMPTY, TAG);

        char firstChar = sendableString.charAt(0);

        PacketFromServer packet = new PacketFromServer(
                sendStorage.takeNextInternalPacketID(),
                EPacketFromServer.ofSymbol(firstChar));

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
        packetToServerUtil.addVars(packet, vars);
        return packet;
    }

    public PacketFromServer makePacketFromServer(@NonNull String receivedString) {

        if (receivedString.isEmpty())
            throw MException.get(EProdException.PACKET_STRING_EMPTY, TAG);
        else if (receivedString.length() < 2)
            throw MException.get(EProdException.PACKET_STRING_NO_PAYLOAD, TAG);

        char firstChar = receivedString.charAt(0);

        PacketFromServer packet = new PacketFromServer(
                sendStorage.takeNextInternalPacketID(),
                EPacketFromServer.ofSymbol(firstChar));

        // payload
        List<String> vars = new ArrayList<>();
        Collections.addAll(vars,
                receivedString
                        .substring(1)
                        .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
        packet.setVars(vars);

        return packet;
    }

//    public Packet get(EPacketToServer ePacketToServer, List<String> vars) {
//        Packet packet = new Packet(
//                sendStorage.takeNextInternalPacketID(),
//                false,
//                null,
//                ePacketToServer);
//        packet.setVars(vars);
//        return packet;
//    }
}
