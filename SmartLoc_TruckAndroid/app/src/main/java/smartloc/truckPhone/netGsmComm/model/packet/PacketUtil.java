package smartloc.truckPhone.netGsmComm.model.packet;


import android.location.Location;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import smartloc.truckPhone.components.exceptions.EProdException;
import smartloc.truckPhone.components.exceptions.MException;
import smartloc.truckPhone.features.tracking.model.Position;
import smartloc.truckPhone.netGsmComm.controller.compression.Compressor;
import smartloc.truckPhone.utils.Util;


// =================================================================================================
// TODO Dagger scope to SchedulerPositionedWaitingRoom dependencies
@Singleton
public class PacketUtil {


    private final String TAG = getClass().getSimpleName();

    private Util util;


    // CONSTRUCTOR
    // =============================================================================================
    @Inject
    public PacketUtil(@NonNull Util util) {
        this.util = util;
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
     * @param increment small number adding seconds to consecutive <tt>PositionS</tt> in order to
     *                  keep original order of <tt>PacketS</tt> being sent in the system - it must
     *                  be provided by <tt>SchedulerPositiondeWaitingRoom</tt> by incrementation from
     *                  0 with each packet receiving fresh position
     */
    public void setPositionInPacket(@NonNull Packet packet, @Nullable Location location, long increment) {
        Position position = new Position(location, true);
        if (hasId(packet))
            setPositionWhenHasId(packet, position, increment);
        else
            setPositionWhenNoId(packet, position, increment);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * The packets MUST be of type with NO packet-id.
     * @param packet
     * @param position
     * @param increment
     */
    public void setPositionWhenNoId(@NonNull Packet packet, @Nullable Position position, long increment) {
        List<String> oldVars = packet.getVars();
        if (oldVars.size() > 1)
            throw MException.get(EProdException.PACKET_ALREADY_HAS_POSITION, TAG);

        List<String> newVars = new ArrayList<>();
        addPositionToVars(newVars, position, increment);
        newVars.add(oldVars.get(0));
        packet.setVars(newVars);
    }

    //----------------------------------------------------------------------------------------------
    /**
     * The packets MUST be of type WITH packet-id.
     * @param packet <tt>Packet</tt> without <tt>Position</tt> waiting to be filled with one
     * @param position <tt>Position</tt> received from <tt>LocProvider</tt> implementation
     * @param increment small number adding seconds to consecutive <tt>PositionS</tt> in order to
     *                  keep original order of <tt>PacketS</tt> being sent in the system - it must
     *                  be provided by <tt>SchedulerPositiondeWaitingRoom</tt> by incrementation from
     *                  0 with each packet receiving fresh position
     */
    public void setPositionWhenHasId(@NonNull Packet packet, @Nullable Position position, long increment) {
        List<String> oldVars = packet.getVars();
        if (oldVars.size() > 2)
            throw MException.get(EProdException.PACKET_ALREADY_HAS_POSITION, TAG);

        List<String> newVars = new ArrayList<>();
        newVars.add(oldVars.get(0));
        addPositionToVars(newVars, position, increment);
        newVars.add(oldVars.get(1));
        packet.setVars(newVars);
    }

    //----------------------------------------------------------------------------------------------
    @NonNull
    public String toSendableString(Packet packet) {
        StringBuilder sb = new StringBuilder();

        char symbol =
                packet.isFromServer() ?
                        packet.getEPacketTypeFromServer().getSymbol() :
                        packet.getEPacketTypeToServer().getSymbol();

        sb.append(symbol);

        // packet with positions - COMPRESSION of positions
        if (symbol == 'p')
            Compressor.compressPositionPackets(packet, sb);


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




    // PRIVATE
    // =============================================================================================
    private void addPositionToVars(List<String> newVars, Position position, long increment) {
        if (position == null) {
            newVars.add(Long.toString(util.getCurrentTimestamp() + increment));
            newVars.add("");
            newVars.add("");

        }else {
            newVars.add(position.getTime());
            newVars.add(position.getLongitude());
            newVars.add(position.getLatitude());
        }
    }

    //----------------------------------------------------------------------------------------------
    private static String sanitize(@Nullable String string) {
        if (string == null)
            return "";

        string = string.replace(PacketFormat.VARIABLE_SEPARATOR, '.');
        string = string.replace(PacketFormat.PACKET_SEPARATOR, '.');

        return string;
    }

    //----------------------------------------------------------------------------------------------
    private boolean hasId(@NonNull Packet packet) {
        if (packet.getVars().size() > 2)
            throw MException.get(EProdException.PACKET_ID_UNRECOGNIZABLE, TAG);
        return packet.getVars().size() == 2;
    }
}
