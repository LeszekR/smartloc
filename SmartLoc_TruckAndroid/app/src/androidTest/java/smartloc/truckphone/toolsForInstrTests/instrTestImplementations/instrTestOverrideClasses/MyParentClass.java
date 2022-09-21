package smartloc.truckphone.toolsForInstrTests.instrTestImplementations.instrTestOverrideClasses;

import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import static org.mockito.Mockito.spy;

public class MyParentClass {

    private final String TAG = getClass().getSimpleName() + "/" + this.hashCode();

    private final Handler handler;
    private Runnable runnable;

    private volatile long interval = 66;

    private static MyParentClass instance;

    public static MyParentClass getInstance() {
        if (instance == null) {
            instance = spy(new MyParentClass());
            instance.makeRunnable();
        }
        return instance;
    }

    private MyParentClass() {
        final HandlerThread thread = new HandlerThread("MyParent");
        thread.start();
        handler = new Handler(thread.getLooper());
    }

    private void makeRunnable() {
        runnable = this::sendNewLocation;
    }

    public void startLoop(long interval) {
        this.interval = interval;
        Log.d(TAG, "*** MYPARENT_START_LOOP: interval = " + interval + " ***");
        handler.postDelayed(runnable, interval);
    }

    public void stopLoop() {
        interval = 66;
        Log.d(TAG, "*** MYPARENT_STOP_LOOP: interval = " + this.interval + " ***");
    }

    void sendNewLocation() {
        Log.d(TAG, "*** MYPARENT_SEND_NEW_LOCATION: interval = " + this.interval + " ***");
        if (interval == 66)
            return;
        handler.postDelayed(runnable, interval);
    }
}
