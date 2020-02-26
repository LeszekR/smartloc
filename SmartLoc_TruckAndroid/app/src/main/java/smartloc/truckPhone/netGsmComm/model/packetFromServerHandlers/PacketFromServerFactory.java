package smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeFromServer;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketTypeToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketFormat;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;


// =================================================================================================
@Singleton
public class PacketFromServerFactory {


    private final String TAG = getClass().getSimpleName();

    private SendStorage sendStorage;
    private PacketFromServerBox packetFromServerBox;
    private PacketUtil packetUtil;

    // CONSTRUCTOR
    // =============================================================================================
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
    // =============================================================================================
    public Packet get(@NonNull String sendableString) {

        if (sendableString.isEmpty())
            throw MException.get(EProdException.PACKET_STRING_EMPTY, TAG);

        char firstChar = sendableString.charAt(0);

        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                true,
                packetFromServerBox.ofSymbol(firstChar),
                null);

        // payload
        List<String> vars = new ArrayList<>();
        Collections.addAll(vars,
                sendableString
                        .substring(1)
                        .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
        packet.setVars(vars);

        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeFromServer ePacketTypeFromServer, List<String> vars) {
        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                true,
                ePacketTypeFromServer,
                null);
        packet.setVars(vars);
        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeFromServer ePacketTypeFromServer, String... vars) {
        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                true,
                ePacketTypeFromServer,
                null);
        packetUtil.addVars(packet, vars);
        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeToServer ePacketTypeToServer, List<String> vars) {
        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                false,
                null,
                ePacketTypeToServer);
        packet.setVars(vars);
        return packet;
    }
}
