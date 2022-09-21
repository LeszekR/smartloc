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
import smartloc.truckphone.globals.utils.UtilsTime;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.netGsmComm.model.SendStorage;


@Singleton
public class PacketToServerFactory {


    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final SendStorage sendStorage;
    private final PacketToServerUtil packetToServerUtil;
    private final UtilsTime utilsTime;


    @Inject
    public PacketToServerFactory(
            @NonNull SendStorage sendStorage,
            @NonNull PacketToServerUtil packetToServerUtil,
            @NonNull UtilsTime utilsTime) {

        this.sendStorage = sendStorage;
        this.packetToServerUtil = packetToServerUtil;
        this.utilsTime = utilsTime;
    }

    public PacketToServer get(EPacketToServer ePacketToServer, List<String> vars) {
        PacketToServer packet = new PacketToServer(sendStorage.takeNextInternalPacketID(), ePacketToServer);
        packet.setVars(vars);
        return packet;
    }

    public PacketToServer get(EPacketToServer ePacketToServer, String... vars) {
        PacketToServer packet = new PacketToServer(sendStorage.takeNextInternalPacketID(), ePacketToServer);
        packetToServerUtil.addVars(packet, vars);
        return packet;
    }

    public PacketToServer get(@NonNull String sendableString) {

        if (sendableString.isEmpty())
            throw MException.get(EProdException.PACKET_STRING_EMPTY, TAG);
        else if (sendableString.length() < 2)
            throw MException.get(EProdException.PACKET_STRING_NO_PAYLOAD, TAG);

        char firstChar = sendableString.charAt(0);

        PacketToServer packet = new PacketToServer(
                sendStorage.takeNextInternalPacketID(),
                EPacketToServer.ofSymbol(firstChar));

        // payload
        List<String> vars = new ArrayList<>();
        Collections.addAll(vars,
                sendableString
                        .substring(1)
                        .split(Pattern.quote(String.valueOf(PacketFormat.VARIABLE_SEPARATOR)), -1));
        packet.setVars(vars);

        return packet;
    }


    /**
     * <tt>PacketS</tt> with empty coordinates but with timestamp of their creation are put in
     * <tt>SchedulerPositionedWaitingRoom</tt>.
     * <br><br>If they finally get non-null <tt>Position</tt> then
     * empty coordinates get replaced with true ones in <tt>SchedulerPositionedWaitingRoom.sendAllPackets</tt>.
     * <br><br>If getting <tt>Location</tt> fails then they are sent to server with empty coordinates
     * but still with timestamp - except from <tt>singlePositionRequest PacketS</tt> which are then
     * replaced with {@link EEventReport#LOCATING_UNAVAILABLE} since sending them with null
     * <tt>Location</tt> does not make sense, but instead server gets informed about what causes
     * locating unavailability.
     * @param ePacketToServer <tt>Packet</tt> type
     * @param vars <tt>Packet's</tt> payload
     * @return fully formed <tt>Packet</tt> with empty strings in place of coordinates
     */
    public PacketToServer getWithEmptyCoords(EPacketToServer ePacketToServer, String... vars) {
        String[] positionWithTimeNoCoords = {Long.toString(utilsTime.currentTimestamp()), "", ""};
        ArrayList<String> varsList = new ArrayList<>();
        Collections.addAll(varsList, positionWithTimeNoCoords);
        Collections.addAll(varsList, vars);
        return get(ePacketToServer, varsList);
    }
}