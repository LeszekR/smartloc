package smartloc.truckphone.netGsmComm.model.packet;


import android.location.Location;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckphone.features.tracking.controller.LocTracker;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.features.tracking.model.PositionFactory;
import smartloc.truckphone.globals.configuration.Config;
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.netGsmComm.controller.compression.PositionsCompressor;
import smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive.scheduler.SchedulerPositionedWaitingRoom;
import smartloc.truckphone.netGsmComm.model.SendStorage;

import static smartloc.truckphone.globals.utils.UtilStatic.isPositionRequest;

// TODO 9: Dagger scope to SchedulerPositionedWaitingRoom dependencies
@Singleton
public class PacketToServerUtil {


    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final Config config;
    private final UtilsTime utilsTime;
    private final SendStorage sendStorage;
    private final PositionFactory positionFactory;
    private final PositionsCompressor positionsCompressor;


    @Inject
    public PacketToServerUtil(
            @NonNull Config config,
            UtilsTime utilsTime,
            @NonNull SendStorage sendStorage,
            @NonNull PositionFactory positionFactory,
            @NonNull PositionsCompressor positionsCompressor) {

        this.config = config;
        this.utilsTime = utilsTime;
        this.sendStorage = sendStorage;
        this.positionFactory = positionFactory;
        this.positionsCompressor = positionsCompressor;
    }


    // PUBLIC
    // ==============================================================================================
    /**
     * For use by {@link SchedulerPositionedWaitingRoom} to fill position in <tt>PacketS</tt>
     * waiting for being sent.
     * <br> The packets MUST NOT have position set - otherwise exception will be thrown. In order to
     * achieve that the packets must only be created by <tt>PacketToServerHandler_...</tt> classes
     * with their <tt>build</tt> methods that skip adding position to packet.
     * (E.g. <tt>PacketToServerHandler_Message</tt> and the likes). Those packet-handlers are only to
     * be used in <tt>SchedulerMailbox</tt>.
     * <br><br>
     * If <tt>packet</tt> waited for <tt>Location</tt> longer than {@link Config#MAX_AGE_LAST_LOC}
     * and it is NOT position-request <tt>Packet</tt> then the coordinates will be left empty. This
     * is to prevent sending packets telling phone events with locations far from where given event
     * actually took place. It is better to send such <tt>Packet</tt> with no coordinates then
     * although they will still have the event's timestamp.
     * @param location <tt>Location</tt> received from {@link LocTracker}
     * @param packet {@link Packet} without <tt>Position</tt> waiting to be filled with one
     */
//     * @param increment small number adding seconds to consecutive <tt>PositionS</tt> in order to
//     *                  keep original order of <tt>PacketS</tt> being sent in the system - it must
//     *                  be provided by <tt>SchedulerPositiondeWaitingRoom</tt> by incrementation from
//     *                  0 with each packet receiving fresh position
    public void setPositionInPacket(@NonNull Packet packet, @Nullable Location location) {

        if (!isPositionRequest((PacketToServer) packet)) {
            long packetCreationTime = Long.parseLong(packet.getVars().get(0));
            if (packetCreationTime < utilsTime.nowMillis() - config.MAX_AGE_LAST_LOC)
                location = null;
        }

        boolean fullTimestamp = packet.getEPacketToServer().isFullTimestamp();
        Position position = positionFactory.makePosition(location, fullTimestamp);

        List<String> vars = packet.getVars();
        // TODO 9: now positions reported to the server will carry the exact time of their reception
        //  from LocationManager.
        //  .
        //  Remove the following line if it's better to keep time of scheduling instead of
        //  time of finally received position. Then set the time in the packet where it is created.
        //  .
        //  Time of position allows for slightly more frequent absorption of packets (they must have
        //  identical position for that and all Packets waiting in SchedulerPositionedWaitingRoom
        //  receive the same location). Time of scheduling preserves true sequence of scheduled
        //  events and messages.
        vars.set(0, position.getTime());
        vars.set(1, position.getLongitude());
        vars.set(2, position.getLatitude());
    }

    @NonNull
    public String toSendableString(PacketToServer packet) {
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

    /**
     * <p>Turns all packets of this <code>CompositePacket</code> into one string separating them
     * with <code>PACKET_SEPARATOR</code> from {@link PacketFormat}.
     */
    @NonNull
    public String toSendableString(CompositePacketToServer compositePacket) {

        StringBuilder sb = new StringBuilder();

        for (PacketToServer packet : compositePacket.getPackets()) {
            sb.append(PacketFormat.PACKET_SEPARATOR);
            sb.append(toSendableString(packet));
        }

        return sb.toString().substring(1);
    }


    public void addVars(Packet packet, String[] vars) {
        if (vars != null) {
            List<String> varsList = new ArrayList<>();
            Collections.addAll(varsList, vars);
            packet.setVars(varsList);
        }
    }


    /**
     * Absorbs payload of {@link PacketToServer} containing just one string into another packet of the same
     * type. The destination <tt>PacketToServer</tt> now contains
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
    public boolean absorbOneStringPacket(@NonNull PacketToServer packet, @NonNull PacketToServer otherPacket) {
        List<String> vars = packet.getVars();
        List<String> otherPacketVars = otherPacket.getVars();

        if (haveDifferentPositions(vars, otherPacketVars))
            return false;

        for (int i = 3; i < otherPacketVars.size(); i++)
            vars.add(otherPacketVars.get(i)); // payload

        // TODO 1: make sure this line is correct - was absent in original code in PacketToServer_Handler...S
        //  from where the whole method has been moved here - test whether modified List of packets
        //  is saved in ShredPreferences
        sendStorage.getPacketsToSend().remove(otherPacket);

        return true;
    }


    // PRIVATE
    // ==============================================================================================
    private boolean haveDifferentPositions(List<String> vars, List<String> otherPacketVars) {
        return !vars.get(0).equals(otherPacketVars.get(0)) // timestamp
                || !vars.get(1).equals(otherPacketVars.get(1)) // longitude
                || !vars.get(2).equals(otherPacketVars.get(2)); // latitude
    }

    private static String sanitize(@Nullable String string) {
        if (string == null)
            return "";

        string = string.replace(PacketFormat.VARIABLE_SEPARATOR, '.');
        string = string.replace(PacketFormat.PACKET_SEPARATOR, '.');

        return string;
    }

//
//    /**
//     * The packets MUST be of type with NO packet-id.
//     * @param packet <tt>Packet</tt> without <tt>Position</tt> waiting to be filled with one
//     * @param position <tt>Position</tt> received from <tt>LocReceiver</tt> implementation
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
//    //    /**
//     * The packets MUST be of type WITH packet-id.
//     * @param packet <tt>Packet</tt> without <tt>Position</tt> waiting to be filled with one
//     * @param position <tt>Position</tt> received from <tt>LocReceiver</tt> implementation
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
//    //    private void addPositionToVars(List<String> newVars, Position position) {
//        newVars.add(position.getTime());
//        newVars.add(position.getLongitude());
//        newVars.add(position.getLatitude());
//    }
//
//    //    private boolean hasId(@NonNull Packet packet) {
//        if (packet.getVars().size() > 2)
//            throw MException.get(EProdException.PACKET_ID_UNRECOGNIZABLE, TAG);
//        return packet.getVars().size() == 2;
//    }
}
