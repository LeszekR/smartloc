package smartloc.truckPhone.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlers;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlers;


// =================================================================================================
@Singleton
public class PacketFactory {


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketFactory (){}


    // PUBLIC
    // =============================================================================================
    public Packet get(String sendableString, int internalPacketID, boolean fromServer) {
        Packet packet = new Packet();

        packet.setInternalPacketID(internalPacketID);
        packet.setFromServer(fromServer);

        if (sendableString.length() > 0) {
            char firstChar = sendableString.charAt(0);

            if (fromServer)
                packet.setEPacketTypeFromServer(PacketFromServerHandlers.ofSymbol(firstChar));
            else
                packet.setEPacketTypeToServer(PacketToServerHandlers.ofSymbol(firstChar));

            List<String> vars = packet.getVars();
            Collections.addAll(vars,
                    sendableString
                            .substring(1)
                            .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
            packet.setVars(vars);
        }
        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeFromServer ePacketTypeFromServer, int internalPacketID, List<String> vars) {
        Packet packet = new Packet();
        packet.setEPacketTypeFromServer(ePacketTypeFromServer);
        packet.setInternalPacketID(internalPacketID);
        packet.setVars(vars);
        packet.setFromServer(true);
        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeFromServer ePacketTypeFromServer, int internalPacketID, String... vars) {
        Packet packet = new Packet();

        List<String> varsList = new ArrayList<>();
        Collections.addAll(varsList, vars);

        packet.setEPacketTypeFromServer(ePacketTypeFromServer);
        packet.setInternalPacketID(internalPacketID);
        packet.setVars(varsList);
        packet.setFromServer(true);
        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeToServer ePacketTypeToServer, int internalPacketID, List<String> vars) {
        Packet packet = new Packet();

        packet.setEPacketTypeToServer(ePacketTypeToServer);
        packet.setInternalPacketID(internalPacketID);
        packet.setVars(vars);
        packet.setFromServer(false);
        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketTypeToServer ePacketTypeToServer, int internalPacketID, String... vars) {
        Packet packet = new Packet();

        List<String> varsList = new ArrayList<>();
        Collections.addAll(varsList, vars);

        packet.setEPacketTypeToServer(ePacketTypeToServer);
        packet.setInternalPacketID(internalPacketID);
        packet.setVars(varsList);
        packet.setFromServer(false);
        return packet;
    }
}
