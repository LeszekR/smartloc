package smartloc.truckPhone.netGsmComm.model.packet;


import android.location.Location;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.features.tracking.model.PositionFactory;
import smartloc.truckPhone.netGsmComm.controller.compression.PositionsCompressor;
import smartloc.truckPhone.netGsmComm.model.SendStorage;


// =================================================================================================
// TODO Dagger scope to SchedulerPositionedWaitingRoom dependencies
@Singleton
public class PacketUtil {


    private final String TAG = getClass().getSimpleName();

    private SendStorage sendStorage;
    private PositionFactory positionFactory;
    private PositionsCompressor positionsCompressor;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketUtil(
            @NonNull SendStorage sendStorage,
            @NonNull PositionFactory positionFactory,
            @NonNull PositionsCompressor positionsCompressor) {

        this.sendStorage = sendStorage;
        this.positionFactory = positionFactory;
        this.positionsCompressor = positionsCompressor;
    }


    // PUBLIC
    // =============================================================================================
    /**
     * For use by <tt>SchedulerPositionedWaitingRoom</tt> to fill position in <tt>PacketS</tt>
     * waiting for being sent.
     * <br> The packets MUST NOT have position set - otherwise exception will be thrown. In order to
     * achieve that the packets must only be created by <tt>PacketToServerHandler_...</tt> classes
     * with their <tt>build</tt> methods that skip adding position to packet.
     * (E.g. <tt>PacketToServerHandler_Message</tt> and the likes). Those packet-handlers are only to
     * be used in <tt>SchedulerMailbox</tt>.
     * @param location <tt>Location</tt> received from <tt>LocProvider</tt> implementation
     * @param packet <tt>Packet</tt> without <tt>Position</tt> waiting to be filled with one
//     * @param increment small number adding seconds to consecutive <tt>PositionS</tt> in order to
//     *                  keep original order of <tt>PacketS</tt> being sent in the system - it must
//     *                  be provided by <tt>SchedulerPositiondeWaitingRoom</tt> by incrementation from
//     *                  0 with each packet receiving fresh position
     */
    public void setPositionInPacket(@NonNull Packet packet, @Nullable Location location) { //}, long increment) {

        boolean fullTimestamp = packet.getEPacketToServer().isFullTimestamp();
        Position position = positionFactory.makePosition(location, fullTimestamp);

        List<String> vars = packet.getVars();
        // TODO remove the following line if it's better to replace time of scheduling with time of
        //  finally received position. Time of position allows for slightly more frequent absorption
        //  of packets (they must have identical position for that and all Packets waiting in
        //  SchedulerPositionedWaitingRoom receive the same location). Time of scheduling preserves
        //  true sequence of scheduled events and messages.
        vars.set(0, position.getTime());
        vars.set(1, position.getLongitude());
        vars.set(2, position.getLatitude());
    }

    //----------------------------------------------------------------------------------------------
    @NonNull
    public String toSendableString(Packet packet) {
        StringBuilder sb = new StringBuilder();

        char symbol =
                packet.isFromServer() ?
                        packet.getEPacketFromServer().getSymbol() :
                        packet.getEPacketToServer().getSymbol();

        sb.append(symbol);

        // packet with positions - COMPRESSION of positions
        if (symbol == 'p')
            positionsCompressor.compressPositionPackets(packet, sb);


        // all non-positions packets
        else {
            List<String> vars = packet.getVars();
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

    //----------------------------------------------------------------------------------------------
    /**
     * <p>Turns all packets of this <code>CompositePacket</code> into one string separating them
     * with <code>PACKET_SEPARATOR</code> from {@link PacketFormat}.
     */
    @NonNull
    public String toSendableString(CompositePacket compositePacket) {

        StringBuilder sb = new StringBuilder();

        for (Packet packet : compositePacket.getPackets()) {
            sb.append(PacketFormat.PACKET_SEPARATOR);
            sb.append(toSendableString(packet));
        }

        return sb.toString().substring(1);
    }

    // ---------------------------------------------------------------------------------------------
    public void addVars(Packet packet, String[] vars) {
        if (vars != null) {
            List<String> varsList = new ArrayList<>();
            Collections.addAll(varsList, vars);
            packet.setVars(varsList);
        }
    }

    // ---------------------------------------------------------------------------------------------
    /**
     * Absorbs payload of <tt>Packet</tt> containing just one string into another packet of the same
     * type. The destination <tt>Packet</tt> now contains
     * <ul>
     *     <li>packet id-symbol</li>
     *     <li>original <tt>Position's</tt> timestamp-longitude-lattitude-payload</li>
     *     <li>separator <tt>char</tt> '^' between combined packets</li>
     *     <li>absorbed <tt>Position's</tt> timestamp-longitude-lattitude-payload</li>
     * </ul>
     * Such absorption can be performed multiple times leading to creation of a single <tt>Packet</tt>
     * containing aggregated positions-with-payloads of many packets of the same type.
     *
     * @param packet <tt>Packet</tt> into which we will try to absorb otherPacket
     * @param otherPacket <tt>Packet</tt> to be absorbed
     * @return <tt>true</tt> - <tt>otherPacket</tt> has been absorbed, <tt>false</tt> - <tt>otherPacket</tt>
     * has not been absorbed
     */
    public boolean absorbOneStringPacket(@NonNull Packet packet, @NonNull Packet otherPacket) {
        List<String> vars = packet.getVars();
        List<String> otherPacketVars = otherPacket.getVars();

        if (haveDifferentPositions(vars, otherPacketVars))
            return false;

        for (int i = 3; i < otherPacketVars.size(); i++)
            vars.add(otherPacketVars.get(i)); // payload

        // TODO make sure this line is correct - was absent in original code in PacketToServer_Handler...S
        //  from where the whole method has been moved here
        sendStorage.getPacketsToSend().remove(otherPacket);

        return true;
    }


    // PRIVATE
    // =============================================================================================
    private boolean haveDifferentPositions(List<String> vars, List<String> otherPacketVars) {
        return !vars.get(0).equals(otherPacketVars.get(0)) // timestamp
                || !vars.get(1).equals(otherPacketVars.get(1)) // longitude
                || !vars.get(2).equals(otherPacketVars.get(2)); // latitude
    }

    //----------------------------------------------------------------------------------------------
    private static String sanitize(@Nullable String string) {
        if (string == null)
            return "";

        string = string.replace(PacketFormat.VARIABLE_SEPARATOR, '.');
        string = string.replace(PacketFormat.PACKET_SEPARATOR, '.');

        return string;
    }

//    // ---------------------------------------------------------------------------------------------
//    /**
//     * The packets MUST be of type with NO packet-id.
//     * @param packet <tt>Packet</tt> without <tt>Position</tt> waiting to be filled with one
//     * @param position <tt>Position</tt> received from <tt>LocProvider</tt> implementation
//     */
//    private void setPositionWhenNoId(@NonNull Packet packet, @NonNull Position position) { //}, long increment) {
////        List<String> oldVars = packet.getVars();
////        if (oldVars.size() > 1)
////            throw MException.get(EProdException.PACKET_ALREADY_HAS_POSITION, TAG);
////
////        List<String> newVars = new ArrayList<>();
////        addPositionToVars(newVars, position); //, increment);
////        newVars.add(oldVars.get(0));
////        packet.setVars(newVars);
////
//        List<String> vars = packet.getVars();
//        vars.set(1, position.getTime());
//        vars.set(2, position.getLongitude());
//        vars.set(3, position.getLatitude());
//    }
//
//    //----------------------------------------------------------------------------------------------
//    /**
//     * The packets MUST be of type WITH packet-id.
//     * @param packet <tt>Packet</tt> without <tt>Position</tt> waiting to be filled with one
//     * @param position <tt>Position</tt> received from <tt>LocProvider</tt> implementation
//     */
//    private void setPositionWhenHasId(@NonNull Packet packet, @NonNull Position position) { //, long increment) {
//        List<String> oldVars = packet.getVars();
//        if (oldVars.size() > 2)
//            throw MException.get(EProdException.PACKET_ALREADY_HAS_POSITION, TAG);
//
//        List<String> newVars = new ArrayList<>();
//        newVars.add(oldVars.get(0));
//        addPositionToVars(newVars, position); //, increment);
//        newVars.add(oldVars.get(1));
//        packet.setVars(newVars);
//    }
//
//    //----------------------------------------------------------------------------------------------
//    private void addPositionToVars(List<String> newVars, Position position) {
//        newVars.add(position.getTime());
//        newVars.add(position.getLongitude());
//        newVars.add(position.getLatitude());
//    }
//
//    //----------------------------------------------------------------------------------------------
//    private boolean hasId(@NonNull Packet packet) {
//        if (packet.getVars().size() > 2)
//            throw MException.get(EProdException.PACKET_ID_UNRECOGNIZABLE, TAG);
//        return packet.getVars().size() == 2;
//    }
}
