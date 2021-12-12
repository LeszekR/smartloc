//package smartloc.truckphone.unitTestImplementations.unitTestSuperclasses;
//
//import android.app.Application;
//import android.content.Context;
//import android.os.Bundle;
//import android.os.StrictMode;
//
//import org.junit.runners.model.InitializationError;
//import org.robolectric.RobolectricTestRunner;
//
//import androidx.test.runner.AndroidJUnitRunner;
//import smartloc.truckphone.instrTestImplementations.instrTestOverrideClasses.InstrTestMain;
//
//public class MockRobolectricTestRunner extends RobolectricTestRunner {
//
//    public MockRobolectricTestRunner(Class<?> testClass) throws InitializationError {
//        super(testClass);
//    }
//
//    // source
//    // https://medium.com/appunite-edu-collection/ui-testing-on-android-with-dagger-espresso-and-mockito-12d37e5f613d
//    @Override
//    public void onCreate(Bundle arguments) {
//        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());
//        super.onCreate(arguments);
//    }
//
//    // source
//    // https://medium.com/appunite-edu-collection/ui-testing-on-android-with-dagger-espresso-and-mockito-12d37e5f613d
//    // https://www.vogella.com/tutorials/AndroidTesting/article.html
//    @Override
//    public Application newApplication(ClassLoader cl, String className, Context context)
//            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
//
//        return super.newApplication(cl, InstrTestMain.class.getName(), context);
//    }
//}
