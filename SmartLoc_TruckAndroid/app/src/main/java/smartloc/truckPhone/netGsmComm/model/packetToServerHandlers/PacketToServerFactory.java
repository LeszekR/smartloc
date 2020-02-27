package smartloc.truckPhone.netGsmComm.model.packetToServerHandlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.truckPhone.netGsmComm.model.SendStorage;
import smartloc.truckPhone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckPhone.netGsmComm.model.packet.Packet;
import smartloc.truckPhone.netGsmComm.model.packet.PacketUtil;
import smartloc.truckPhone.utils.Util;


// =================================================================================================
@Singleton
public class PacketToServerFactory {


    private final String TAG = getClass().getSimpleName();

    private SendStorage sendStorage;
    private PacketUtil packetUtil;
    private Util util;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketToServerFactory(
            @NonNull SendStorage sendStorage,
            @NonNull PacketUtil packetUtil,
            @NonNull Util util) {

        this.sendStorage = sendStorage;
        this.packetUtil = packetUtil;
        this.util = util;
    }


    // PUBLIC
    // =============================================================================================
    public Packet get(EPacketToServer ePacketToServer, List<String> vars) {
        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                false,
                null,
                ePacketToServer);
        packet.setVars(vars);
        return packet;
    }

    //----------------------------------------------------------------------------------------------
    public Packet get(EPacketToServer ePacketToServer, String... vars) {
        Packet packet = new Packet(
                sendStorage.takeNextInternalPacketID(),
                false,
                null,
                ePacketToServer);
        packetUtil.addVars(packet, vars);
        return packet;
    }

    // ---------------------------------------------------------------------------------------------
    /**
     * <tt>PacketS</tt> with empty coordinates but with timestamp of their creation are put in
     * <tt>SchedulerPositionedWaitingRoom</tt>.
     * <br><br>If they finally get non-null <tt>Position</tt> then
     * empty coordinates get replaced with true ones in <tt>SchedulerPositionedWaitingRoom.scheduleAllPackets</tt>.
     * <br><br>If getting <tt>Location</tt> fails then they are sent to server with empty coordinates
     * but still with timestamp - (apart from <tt>singlePositionRequest PacketS</tt> which are then
     * removed since sending them with null <tt>Location</tt> does not make sense).
     * @param ePacketToServer <tt>Packet</tt> type
     * @param vars <tt>Packet's</tt> payload
     * @return fully formed <tt>Packet</tt> with empty strings in place of coordinates
     */
    public Packet getWithEmptyCoords(EPacketToServer ePacketToServer, String... vars) {
        String[] emptyPosition = {Long.toString(util.getCurrentTimestamp()), "", ""};
        ArrayList<String> varsList = new ArrayList<>();
        Collections.addAll(varsList, emptyPosition);
        Collections.addAll(varsList, vars);
        return get(ePacketToServer, varsList);
    }
}