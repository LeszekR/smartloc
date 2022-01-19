package smartloc.truckphone.netGsmComm.model;


import org.jetbrains.annotations.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class BinaryDataWrapper {
    @Getter @NotNull private final String name;
    @Getter @NotNull private final String filename;
    @Getter @NotNull private final byte[] data;
}
