package smartloc.driver.communication;

import android.util.Log;

import java.util.List;

import smartloc.driver.Util;
import smartloc.driver.communication.raw.RawReceiver;

public class Receiver {
    //Data
    private RawReceiver rawReceiver = new RawReceiver();

    //Constants
    private static final String LOG_TAG = "Receiver";

    //Getters
    public RawReceiver getRawReceiver() {
        return rawReceiver;
    }

    public void received(CompositePacket compositePacket) {
        for (Packet packet : compositePacket.getPackets()) {
            received(packet);
        }
    }

    private void received(Packet packet) {
        List<String> vars = packet.getVars();

        try {
            switch (packet.getPacketTypeFromServer()) {
                case CONFIRMED_TEXT_MESSAGE_RECEPTION:
                    ReceivedPacketInterpreter.receivedConfirmedTextMessageReception(Long.valueOf(vars.get(0)), Integer.valueOf(vars.get(1))); // TODO: sequence
                    break;

                case CONFIRMED_TEXT_MESSAGE_VIEW:
                    ReceivedPacketInterpreter.receivedConfirmedTextMessageView(Long.valueOf(vars.get(0)), Integer.valueOf(vars.get(1))); // TODO: sequence
                    break;

                case TEXT_MESSAGE:
                    ReceivedPacketInterpreter.receivedTextMessage(Integer.valueOf(vars.get(0)), Long.valueOf(vars.get(1)), vars.get(2), vars.get(3));
                    break;

                case ORDER:
                    ReceivedPacketInterpreter.receivedOrder(Integer.valueOf(vars.get(0)),
                            vars.get(1),
                            vars.get(2),
                            vars.get(3),
                            vars.get(4),
                            vars.get(5));
            }
        }
        catch( Exception e ) {
            Log.e(LOG_TAG, "Could not parse received packet: " + Util.exceptionToString(e));
        }
    }
}
