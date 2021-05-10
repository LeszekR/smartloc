package smartloc.truckphone.netGsmComm.controller.sendReceive.sendReceive;

public enum ESendNowMode {

    /** When {@link smartloc.truckphone.netGsmComm.model.SendStorage} holds <tt>URGENT_ONLY</tt> as current
     * <tt>sendNowMode</tt> then{@link Sender} will only send all <tt>Packets</tt> waiting for
     * sending to server, regardless of availability of WiFi or even network - it will use sms if necessary.
     * <br><br>
     */
    ALL,

    /**
     * When {@link smartloc.truckphone.netGsmComm.model.SendStorage} holds <tt>URGENT_ONLY</tt> as current
     * <tt>sendNowMode</tt> then {@link Sender} will only send <tt>Packets</tt> that should be
     * sent immediately and leave all the rest till WiFi is available. This is intended to save on
     * transfer, especially wen packets sent via sms.
     * <br><br>EXAMPLE <tt>Packets</tt> that will be send when <tt>ESendMode=URGENT_ONLY</tt>:
     * <ul>
     *     <li> {@link smartloc.truckphone.netGsmComm.model.packet.EPacketToServer#POSITION_REPORT},
     *     <li>{@link smartloc.truckphone.netGsmComm.model.packet.EPacketToServer#EVENT_REPORT}),
     * </ul>
     * <br><br>
     */
    URGENT_ONLY
}
