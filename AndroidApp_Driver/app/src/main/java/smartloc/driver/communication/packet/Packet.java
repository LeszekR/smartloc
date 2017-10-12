package smartloc.driver.communication.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import smartloc.driver.utils.BinaryDataWrapper;


//==================================================================================================
public class Packet {

    //Data: type, ids, packet management info
    private int internalPacketID = -1;
    private boolean fromServer;
    private PacketTypeFromServer packetTypeFromServer = PacketTypeFromServer.UNKNOWN;
    private PacketTypeToServer packetTypeToServer = PacketTypeToServer.UNKNOWN;
    private long timestampWhenFirstScheduledToSend;
    private boolean absorbedByAnotherPacket;

    // Data: payload
    private List<String> vars;
    private BinaryDataWrapper binaryData;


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
                packetTypeFromServer = PacketTypeFromServer.ofSymbol(firstChar);
            else
                packetTypeToServer = PacketTypeToServer.ofSymbol(firstChar);

            Collections.addAll(vars, sendableString
                    .substring(1)
                    .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
        }
    }

    //----------------------------------------------------------------------------------------------
    public Packet(PacketTypeFromServer packetTypeFromServer, int internalPacketID, List<String> vars) {
        this.packetTypeFromServer = packetTypeFromServer;
        this.internalPacketID = internalPacketID;
        this.vars = vars;
        fromServer = true;
        binaryData = null;
    }

    //----------------------------------------------------------------------------------------------
    public Packet(PacketTypeFromServer packetTypeFromServer, int internalPacketID, String... vars) {
        List<String> varsList = new ArrayList<>();
        Collections.addAll(varsList, vars);

        this.packetTypeFromServer = packetTypeFromServer;
        this.internalPacketID = internalPacketID;
        this.vars = varsList;
        fromServer = true;
        binaryData = null;
    }

    //----------------------------------------------------------------------------------------------
    public Packet(PacketTypeToServer packetTypeToServer, int internalPacketID, List<String> vars) {
        this.packetTypeToServer = packetTypeToServer;
        this.internalPacketID = internalPacketID;
        this.vars = vars;
        fromServer = false;
        binaryData = null;
    }

    //----------------------------------------------------------------------------------------------
    public Packet(PacketTypeToServer packetTypeToServer, int internalPacketID, String... vars) {
        List<String> varsList = new ArrayList<>();
        Collections.addAll(varsList, vars);

        this.packetTypeToServer = packetTypeToServer;
        this.internalPacketID = internalPacketID;
        this.vars = varsList;
        fromServer = false;
        binaryData = null;
    }


    // Public
    //==============================================================================================
    public String toSendableString() {
        StringBuilder sb = new StringBuilder();

        if (fromServer)
            sb.append(packetTypeFromServer.getSymbol());
        else
            sb.append(packetTypeToServer.getSymbol());

        boolean any = false;

        for (String var : vars) {
            if (any)
                sb.append(PacketFormat.VARIABLE_SEPARATOR);

            sb.append(sanitize(var));
            any = true;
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
    private static String sanitize(String string) {
        if (string == null)
            return "";

        string = string.replace(PacketFormat.VARIABLE_SEPARATOR, '.');
        string = string.replace(PacketFormat.PACKET_SEPARATOR, '.');

        return string;
    }


    //Getters
    //==============================================================================================
    public boolean isFromServer() {
        return fromServer;
    }
    public int getInternalPacketID() {
        return internalPacketID;
    }
    public BinaryDataWrapper getBinaryData() {
        return binaryData;
    }
    public PacketTypeFromServer getPacketTypeFromServer() {
        return packetTypeFromServer;
    }
    public PacketTypeToServer getPacketTypeToServer() {
        return packetTypeToServer;
    }
    public List<String> getVars() { return vars; }
    public long getTimeWhenFirstScheduledToSend() {
        return timestampWhenFirstScheduledToSend;
    }
    public boolean getAbsorbedByAnotherPacket() {
        return absorbedByAnotherPacket;
    }


    //Setters
    //==============================================================================================
    public void setTimestampWhenFirstScheduledToSend(long timestampWhenFirstScheduledToSend) {
        this.timestampWhenFirstScheduledToSend = timestampWhenFirstScheduledToSend;
    }
    public void setAbsorbedByAnotherPacket(boolean absorbedByAnotherPacket) {
        this.absorbedByAnotherPacket = absorbedByAnotherPacket;
    }
    public void setBinaryData(BinaryDataWrapper data) {
        binaryData = data;
    }
}
