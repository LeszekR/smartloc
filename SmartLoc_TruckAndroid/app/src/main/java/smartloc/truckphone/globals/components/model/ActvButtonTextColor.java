package smartloc.truckphone.globals.components.model;

import org.jetbrains.annotations.Nullable;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ActvButtonTextColor {
    private final int textId;
    @Nullable private final Integer colorId;
}
