package smartloc.globals.utils;

import javax.inject.Inject;

public class UtilsTime {

    @Inject
    public UtilsTime() { }

    public long nowMillis() {
        return UtilStatic.timeNowMillis();
    }
}
