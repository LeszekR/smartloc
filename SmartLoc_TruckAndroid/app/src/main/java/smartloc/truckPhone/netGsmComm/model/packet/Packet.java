package smartloc.truckPhone.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;
import smartloc.truckPhone.utils.BinaryDataWrapper;


//==================================================================================================
public class Packet {

    @Getter private int internalPacketID = -1;
    @Getter private boolean fromServer;
    @Getter private EPacketTypeFromServer ePacketTypeFromServer = EPacketTypeFromServer.UNKNOWN;
    @Getter private EPacketTypeToServer ePacketTypeToServer = EPacketTypeToServer.UNKNOWN;

    @Setter @Getter private long timestampWhenFirstScheduled;
    @Setter @Getter private boolean absorbedByOtherPacket;

    // Payload
    @Setter @Getter private List<String> vars = new ArrayList<>();
    @Nullable @Setter @Getter private BinaryDataWrapper binaryData = null;


    // CONSTRUCTOR
    // =============================================================================================
    public Packet(
            int internalPacketID,
            boolean fromServer,
            @Nullable EPacketTypeFromServer typeFromServer,
            @Nullable EPacketTypeToServer typeToServer) {

        this.internalPacketID = internalPacketID;
        this.fromServer = fromServer;
        if (typeFromServer != null) this.ePacketTypeFromServer = typeFromServer;
        if (typeToServer != null) this.ePacketTypeToServer = typeToServer;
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


    // Constructors
    //==============================================================================================
//    public Packet(String sendableString, int internalPacketID, boolean fromServer) {
//
//        this.internalPacketID = internalPacketID;
//        this.fromServer = fromServer;
//
//        if (sendableString.length() > 0) {
//            char firstChar = sendableString.charAt(0);
//
//            if (fromServer)
//                ePacketTypeFromServer = PacketFromServerHandlers.ofSymbol(firstChar);
//            else
//                ePacketTypeToServer = PacketToServerHandlers.ofSymbol(firstChar);
//
//            Collections.addAll(vars,
//                    sendableString
//                            .substring(1)
//                            .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
//        }
//    }
//
//    //----------------------------------------------------------------------------------------------
//    public Packet(EPacketTypeFromServer ePacketTypeFromServer, int internalPacketID, List<String> vars) {
//        this.ePacketTypeFromServer = ePacketTypeFromServer;
//        this.internalPacketID = internalPacketID;
//        this.vars = vars;
//        fromServer = true;
//    }
//
//    //----------------------------------------------------------------------------------------------
//    public Packet(EPacketTypeFromServer ePacketTypeFromServer, int internalPacketID, String... vars) {
//        List<String> varsList = new ArrayList<>();
//        Collections.addAll(varsList, vars);
//
//        this.ePacketTypeFromServer = ePacketTypeFromServer;
//        this.internalPacketID = internalPacketID;
//        this.vars = varsList;
//        fromServer = true;
//    }
//
//    //----------------------------------------------------------------------------------------------
//    public Packet(EPacketTypeToServer ePacketTypeToServer, int internalPacketID, List<String> vars) {
//        this.ePacketTypeToServer = ePacketTypeToServer;
//        this.internalPacketID = internalPacketID;
//        this.vars = vars;
//        fromServer = false;
//    }
//
//    //----------------------------------------------------------------------------------------------
//    public Packet(EPacketTypeToServer ePacketTypeToServer, int internalPacketID, String... vars) {
//        List<String> varsList = new ArrayList<>();
//        Collections.addAll(varsList, vars);
//
//        this.ePacketTypeToServer = ePacketTypeToServer;
//        this.internalPacketID = internalPacketID;
//        this.vars = varsList;
//        fromServer = false;
//    }
//    public void setPositionWhenNoId(Position position) {
//        if (vars.size() > 1)
//            throw MException.get(EProdException.PACKET_ALREADY_HAS_POSITION, TAG);
//        List<String> newVars = new ArrayList<>();
//        addPositionToVars(newVars, position);
//        newVars.add(vars.get(0));
//        vars = newVars;
//    }
//
//    //----------------------------------------------------------------------------------------------
//    public void setPositionWhenHasId(Position position) {
//        if (vars.size() > 2)
//            throw MException.get(EProdException.PACKET_ALREADY_HAS_POSITION, TAG);
//        List<String> newVars = new ArrayList<>();
//        newVars.add(vars.get(0));
//        addPositionToVars(newVars, position);
//        newVars.add(vars.get(1));
//        vars = newVars;
//    }
//
//    //----------------------------------------------------------------------------------------------
//    @NonNull
//    public String toSendableString() {
//        StringBuilder sb = new StringBuilder();
//
//        char symbol = fromServer ? ePacketTypeFromServer.getSymbol() : ePacketTypeToServer.getSymbol();
//
//        sb.append(symbol);
//
//        // packet with positions - COMPRESSION of positions
//        if (symbol == 'p')
//            Compressor.compressPositionPackets(this, sb);
//
//            // all non-positions packets
//        else {
//            if (vars.size() > 0) {
//                sb.append(vars.get(0));
//
//                for (int i = 1; i < vars.size(); i++) {
//                    sb.append(PacketFormat.VARIABLE_SEPARATOR);
//                    sb.append(sanitize(vars.get(i)));
//                }
//            }
//        }
//        return sb.toString();
//    }


    // Private
    //==============================================================================================
//    private void addPositionToVars(List<String> newVars, Position position) {
//        newVars.add(position.getTime());
//        newVars.add(position.getLongitude());
//        newVars.add(position.getLatitude());
//    }
//
//    //----------------------------------------------------------------------------------------------
//    private static String sanitize(@Nullable String string) {
//        if (string == null)
//            return "";
//
//        string = string.replace(PacketFormat.VARIABLE_SEPARATOR, '.');
//        string = string.replace(PacketFormat.PACKET_SEPARATOR, '.');
//
//        return string;
//    }
}
