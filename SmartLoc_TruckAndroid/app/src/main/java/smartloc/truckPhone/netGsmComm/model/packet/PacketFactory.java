package smartloc.truckPhone.netGsmComm.model.packet;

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
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlers;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlers;


// =================================================================================================
@Singleton
public class PacketFactory {


    private final String TAG = getClass().getSimpleName();

    private SendStorage sendStorage;
    private PacketFromServerHandlers packetFromServerHandlers;
    private PacketToServerHandlers packetToServerHandlers;

    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketFactory(
            @NonNull SendStorage sendStorage,
            @NonNull PacketFromServerHandlers packetFromServerHandlers,
            @NonNull PacketToServerHandlers packetToServerHandlers) {

        this.sendStorage = sendStorage;
        this.packetFromServerHandlers = packetFromServerHandlers;
        this.packetToServerHandlers = packetToServerHandlers;
    }


    // PUBLIC
    // =============================================================================================
    public Packet get(@NonNull String sendableString, boolean fromServer) {

        if (sendableString.isEmpty())
            throw MException.get(EProdException.PACKET_STRING_EMPTY, TAG);

        char firstChar = sendableString.charAt(0);

        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                fromServer,
                fromServer ? packetFromServerHandlers.ofSymbol(firstChar) : null,
                fromServer ? null : packetToServerHandlers.ofSymbol(firstChar));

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
        addVars(packet, vars);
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

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeToServer ePacketTypeToServer, String... vars) {
        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                false,
                null,
                ePacketTypeToServer);
        addVars(packet, vars);
        return packet;
    }


    // PRIVATE
    // =============================================================================================
    private void addVars(Packet packet, String[] vars) {
        if (vars != null) {
            List<String> varsList = new ArrayList<>();
            Collections.addAll(varsList, vars);
            packet.setVars(varsList);
        }
    }
}
