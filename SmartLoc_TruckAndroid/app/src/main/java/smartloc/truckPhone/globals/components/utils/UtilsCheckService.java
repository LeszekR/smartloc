package smartloc.truckPhone.globals.components.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;

import java.util.List;

import androidx.annotation.NonNull;
import smartloc.truckPhone.globals.components.test_helpers.TestDelayedRunner;


// =================================================================================================

public class UtilsCheckService {

    private static final String TAG = "UtilsCheckService";


    // ---------------------------------------------------------------------------------------------
    public static boolean inRunningServices(@NonNull Context context, @NonNull Class serviceClass, boolean expected,
                                            int delay, int interval, int maxRunTime) throws Exception {
        TestDelayedRunner testDelayedRunner = new TestDelayedRunner() {
            protected boolean task() {return inRunningServices(context, serviceClass);}};
        return testDelayedRunner.runTest(expected, delay, interval, maxRunTime);
    }

    public static boolean inRunningServices(@NonNull Context context, @NonNull Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        assert manager != null;
        for (ActivityManager.RunningServiceInfo serviceInfo : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(serviceInfo.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------------------------------------
    // TODO do NOT throw away until self-restart-service is introduced. Uncomment then and use.
//    public static boolean isServiceCreated(Class serviceClass, boolean expected,
//                                    int delay, int interval, int maxRunTime) throws Exception {
//        TestDelayedRunner testDelayedRunner = new TestDelayedRunner() {
//            protected boolean task() {return isServiceCreated(serviceClass);
//            }
//        };
//        return testDelayedRunner.runTest(expected, delay, interval, maxRunTime);
//    }

    // TODO do NOT throw away until self-restart-service is introduced. Uncomment then and use.
//    public static boolean isServiceCreated(Class serviceClass){
//        if (Utils.sameClass(serviceClass, MainServiceRemote.class))
//            return MainServiceRemote.isCreated();
//        else if (Utils.sameClass(serviceClass, MainServiceLocal.class))
//            return MainServiceLocal.isCreated();
////        if (Utils.sameClass(serviceClass, ServiceBaseMock.class))
////            return ServiceBaseMock.isCreated();
//        throw MException.get(CLASS_NONEXISTENT, "in Utils.isServiceCreated", TAG);
//    }


    // ---------------------------------------------------------------------------------------------
    // TODO do NOT throw away until self-restart-service is introduced. Uncomment then and use.
//    public static boolean isServiceStarted(Class serviceClass, boolean expected,
//                                    int delay, int interval, int maxRunTime) throws Exception {
//        TestDelayedRunner testDelayedRunner = new TestDelayedRunner() {
//            protected boolean task() {return isServiceStarted(serviceClass);    }
//        };
//        return testDelayedRunner.runTest(expected, delay, interval, maxRunTime);
//    }

    // ---------------------------------------------------------------------------------------------
    // TODO do NOT throw away until self-restart-service is introduced. Uncomment then and use.
//    public static boolean isServiceStarted(Class serviceClass) {
//        if (Utils.sameClass(serviceClass, MainServiceRemote.class))
//            return MainServiceRemote.isStarted();
//        else if (Utils.sameClass(serviceClass, MainServiceLocal.class))
//            return MainServiceLocal.isStarted();
////        if (Utils.sameClass(serviceClass, ServiceBaseMock.class))
////            return ServiceBaseMock.isStarted();
//        throw MException.get(CLASS_NONEXISTENT, "in Utils.isServiceCreated", TAG);
//    }


    // ---------------------------------------------------------------------------------------------
    public int countServiceInstances(@NonNull Context context, @NonNull Class serviceClass) {
        Intent serviceIntent = new Intent(serviceClass.getName());
        List<ResolveInfo> matches = context.getPackageManager().queryIntentServices(serviceIntent, 0);
        return matches.size();
    }
}
