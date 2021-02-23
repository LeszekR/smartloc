package smartloc.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;


@Singleton
public class CompositePacketFactory {

    private final PacketToServerFactory packetToServerFactory;
    private final PacketFromServerFactory packetFromServerFactory;


    @Inject
    public CompositePacketFactory(
            @NonNull PacketToServerFactory packetToServerFactory,
            @NonNull PacketFromServerFactory packetFromServerFactory) {

        this.packetToServerFactory = packetToServerFactory;
        this.packetFromServerFactory = packetFromServerFactory;
    }


    public CompositePacketToServer getCompositeTo(@NonNull String sendableString) {
        List<PacketToServer> packets = new ArrayList<>();
        String[] packetArr = sendableString.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)), -1);

        for (String packetString : packetArr) {
            if (packetString.isEmpty())
                continue;

            packets.add(packetToServerFactory.get(packetString));
        }
        return new CompositePacketToServer(packets);
    }

    public CompositePacketFromServer getCompositeFrom(@NonNull String sendableString) {
        List<PacketFromServer> packets = new ArrayList<>();
        String[] packetArr = sendableString.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)), -1);

        for (String packetString : packetArr) {
            if (packetString.isEmpty())
                continue;

            packets.add(packetFromServerFactory.get(packetString));
        }
        return new CompositePacketFromServer(packets);
    }

    public CompositePacketToServer getCompositeTo(List<PacketToServer> packets) {
        return new CompositePacketToServer(packets);
    }

    public CompositePacketToServer getCompositeTo(PacketToServer... packetsArgs) {
        List<PacketToServer> packets = new ArrayList<>();
        Collections.addAll(packets, packetsArgs);
        return new CompositePacketToServer(packets);
    }
}