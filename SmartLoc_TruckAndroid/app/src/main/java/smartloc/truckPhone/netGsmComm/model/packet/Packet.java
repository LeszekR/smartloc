package smartloc.truckPhone.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;
import smartloc.truckPhone.netGsmComm.controller.compression.Compressor;
import smartloc.truckPhone.netGsmComm.model.packetFromServerHandlers.PacketFromServerHandlers;
import smartloc.truckPhone.netGsmComm.model.packetToServerHandlers.PacketToServerHandlers;
import smartloc.truckPhone.utils.BinaryDataWrapper;


//==================================================================================================
public class Packet {

    @Getter private int internalPacketID = -1;
    @Getter private boolean fromServer;
    @Getter private EPacketTypeFromServer ePacketTypeFromServer = EPacketTypeFromServer.UNKNOWN;
    @Getter private EPacketTypeToServer ePacketTypeToServer = EPacketTypeToServer.UNKNOWN;
    @Getter @Setter private long timestampWhenFirstScheduled;
    @Getter @Setter private boolean absorbedByOtherPacket;

    // Payload
    @Getter private List<String> vars;
    @Nullable @Setter @Getter private BinaryDataWrapper binaryData;



    // Constructors
    //==============================================================================================
    public Packet(String sendableString, int internalPacketID, boolean fromServer) {

        this.internalPacketID = internalPacketID;
        this.fromServer = fromServer;
        binaryData = null;
        vars = new ArrayList<>();

        if (sendableString.length() > 0) {
            char firstChar = sendableString.charAt(0);

            if (fromServer)
                ePacketTypeFromServer = PacketFromServerHandlers.ofSymbol(firstChar);
            else
                ePacketTypeToServer = PacketToServerHandlers.ofSymbol(firstChar);

            Collections.addAll(vars,
                    sendableString
                            .substring(1)
                            .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
        }
    }

    //----------------------------------------------------------------------------------------------
    public Packet(EPacketTypeFromServer ePacketTypeFromServer, int internalPacketID, List<String> vars) {
        this.ePacketTypeFromServer = ePacketTypeFromServer;
        this.internalPacketID = internalPacketID;
        this.vars = vars;
        fromServer = true;
        binaryData = null;
    }

    //----------------------------------------------------------------------------------------------
    public Packet(EPacketTypeFromServer ePacketTypeFromServer, int internalPacketID, String... vars) {
        List<String> varsList = new ArrayList<>();
        Collections.addAll(varsList, vars);

        this.ePacketTypeFromServer = ePacketTypeFromServer;
        this.internalPacketID = internalPacketID;
        this.vars = varsList;
        fromServer = true;
        binaryData = null;
    }

    //----------------------------------------------------------------------------------------------
    public Packet(EPacketTypeToServer ePacketTypeToServer, int internalPacketID, List<String> vars) {
        this.ePacketTypeToServer = ePacketTypeToServer;
        this.internalPacketID = internalPacketID;
        this.vars = vars;
        fromServer = false;
        binaryData = null;
    }

    //----------------------------------------------------------------------------------------------
    public Packet(EPacketTypeToServer ePacketTypeToServer, int internalPacketID, String... vars) {
        List<String> varsList = new ArrayList<>();
        Collections.addAll(varsList, vars);

        this.ePacketTypeToServer = ePacketTypeToServer;
        this.internalPacketID = internalPacketID;
        this.vars = varsList;
        fromServer = false;
        binaryData = null;
    }


    // Public
    //==============================================================================================
    @NonNull
    public String toSendableString() {
        StringBuilder sb = new StringBuilder();

        char symbol = fromServer ? ePacketTypeFromServer.getSymbol() : ePacketTypeToServer.getSymbol();

        sb.append(symbol);

        // packet with positions - COMPRESSION of positions
        if (symbol == 'p')
            Compressor.compressPositionPackets(this, sb);

        // all non-positions packets
        else {
            if (vars.size() > 0) {
                sb.append(vars.get(0));

                for (int i = 1; i < vars.size(); i++) {
                    sb.append(PacketFormat.VARIABLE_SEPARATOR);
                    sb.append(sanitize(vars.get(i)));
                }
            }
        }
        return sb.toString();
    }


    // Object methods override
    //==============================================================================================
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Packet))
            return false;

        return internalPacketID == ((Packet) other).internalPacketID;
    }

    //----------------------------------------------------------------------------------------------
    @Override
    public int hashCode() {
        return internalPacketID;
    }


    // Private
    //==============================================================================================
    private static String sanitize(@Nullable String string) {
        if (string == null)
            return "";

        string = string.replace(PacketFormat.VARIABLE_SEPARATOR, '.');
        string = string.replace(PacketFormat.PACKET_SEPARATOR, '.');

        return string;
    }
}
