package smartloc.netGsmComm.model.packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import javax.inject.Inject;
import javax.inject.Singleton;

import androidx.annotation.NonNull;
import smartloc.netGsmComm.model.packetFromServerHandlers.PacketFromServerBox;
import smartloc.netGsmComm.model.packetToServerHandlers.PacketToServerBox;


@Singleton
public class CompositePacketFactory {

    private final PacketToServerBox packetToServerBox;
    private final PacketFromServerBox packetFromServerBox;


    @Inject
    public CompositePacketFactory(
            @NonNull PacketToServerBox packetToServerBox,
            @NonNull PacketFromServerBox packetFromServerBox) {

        this.packetToServerBox = packetToServerBox;
        this.packetFromServerBox = packetFromServerBox;
    }


    public CompositePacketToServer getCompositeTo(@NonNull String sendableString) {
        List<PacketToServer> packets = new ArrayList<>();
        String[] packetArr = sendableString.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)), -1);

        for (String packetString : packetArr) {
            if (packetString.isEmpty())
                continue;

            packets.add(packetToServerBox.get(packetString));
        }
        return new CompositePacketToServer(packets);

    }

    public CompositePacketFromServer getCompositeFrom(@NonNull String sendableString) {
        List<PacketFromServer> packets = new ArrayList<>();
        String[] packetArr = sendableString.split(Pattern.quote(String.valueOf(PacketFormat.PACKET_SEPARATOR)), -1);

        for (String packetString : packetArr) {
            if (packetString.isEmpty())
                continue;

            // TODO TU PRZERWAŁEM - obsłużyć flow pakietów z serwera - czy potrzebny jest po drodze CompositePacketFromServer ??
            packets.add(packetFromServerBox.get(packetString));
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