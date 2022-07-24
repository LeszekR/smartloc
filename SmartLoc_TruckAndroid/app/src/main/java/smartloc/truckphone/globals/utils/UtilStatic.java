package smartloc.truckphone.globals.utils;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.regex.Pattern;

import androidx.annotation.NonNull;
import smartloc.truckphone.exceptions.MException;
import smartloc.truckphone.features.tracking.model.Position;
import smartloc.truckphone.info.infoForServer.EEventReport;
import smartloc.truckphone.info.infoForServer.EventReport;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;
import smartloc.truckphone.netGsmComm.model.packet.EPacketToServer;
import smartloc.truckphone.netGsmComm.model.packet.PacketToServer;

import static android.os.Build.VERSION_CODES.ICE_CREAM_SANDWICH;
import static android.os.Build.VERSION_CODES.JELLY_BEAN;
import static android.os.Build.VERSION_CODES.KITKAT;
import static android.os.Build.VERSION_CODES.LOLLIPOP;
import static android.os.Build.VERSION_CODES.M;
import static android.os.Build.VERSION_CODES.N;
import static android.os.Build.VERSION_CODES.O;
import static android.os.Build.VERSION_CODES.P;
import static smartloc.truckphone.exceptions.EProdException.INTENT_EXTRA_IS_NULL;

public class UtilStatic {

    // All versions of Android OS:
    // https://developer.android.com/guide/topics/manifest/uses-sdk-element.html?hl=ru

    private static final String TAG = "UtilStatic";


    public static boolean isStringNumeric(@Nullable String str) {
        final Pattern pattern = Pattern.compile("-?\\d+(\\.\\d+)?");
        if (str == null)
            return false;
        return pattern.matcher(str).matches();
    }

    public static boolean getIntentBooleanExtra(Intent intent, String key) {
        Bundle extras = intent.getExtras();
        if (extras == null)
            return false;

        Boolean extra = (Boolean) (extras.get(key));
        if (extra == null)
            throw MException.get(INTENT_EXTRA_IS_NULL, TAG, "attempted key: " + key);

        return extra;
    }

    //        public static boolean singleServiceExists(Context context, Class serviceClass) {
//        switch (countServiceInstances(context, serviceClass)) {
//            case 0:
//                logNamePid(context, "UtilStatic SERVICE DOES NOT EXIST: " + serviceClass.getSimpleName());
//                return false;
//            case 1:
//                logNamePid(context, "UtilStatic SERVICE EXISTS: " + serviceClass.getSimpleName());
//                return true;
//            default:
//                throw MException.get(SERVICE_MULTI_INSTANCES, context.getClass().getSimpleName());
//        }
//    }


    public static boolean sameClass(Object A, Object B) {
        return getCanonicalClassName(A).equals(getCanonicalClassName(B));
    }

    public static String getCanonicalClassName(Object A) {
        return (A instanceof Class) ?
                ((Class) A).getCanonicalName() :
                A.getClass().getCanonicalName();
    }

    public static String getSimpleClassName(Object A) {
        return (A instanceof Class) ? ((Class) A).getSimpleName() : A.getClass().getSimpleName();
    }


    /**
     * ANDROID VERSION
     */
    // =============================================================================================
    public static boolean minVersion_ICE_CREAM_SANDWICH() {
        return isSdkVersionMin(ICE_CREAM_SANDWICH);
    }

    public static boolean minVersion_JELLY_BEAN() {
        return isSdkVersionMin(JELLY_BEAN);
    }

    public static boolean minVersion_KITKAT() {
        return isSdkVersionMin(KITKAT);
    }

    public static boolean minVersion_LOLLIPOP() {
        return isSdkVersionMin(LOLLIPOP);
    }

    public static boolean minVersion_M() {
        return isSdkVersionMin(M);
    }

    public static boolean minVersion_N() {
        return isSdkVersionMin(N);
    }

    public static boolean minVersion_O() {
        return isSdkVersionMin(O);
    }

    public static boolean minVersion_P() {
        return isSdkVersionMin(P);
    }

    public static boolean isSdkVersionMax(int version) {
        return Build.VERSION.SDK_INT <= version;
    }

    public static boolean isSdkVersionMin(int version) {
        return Build.VERSION.SDK_INT >= version;
    }


    public static boolean isSdkVersionExactly(int version) {
        return Build.VERSION.SDK_INT == version;

//        switch (version) {
//            case 14:
//                /**
//                 * October 2011: Android 4.0.
//                 *
//                 * <p>Applications targeting this or a later release will get these
//                 * new changes in behavior:</p>
//                 * <ul>
//                 * <li> For devices without a dedicated menu key, the software compatibility
//                 * menu key will not be shown even on phones.  By targeting Ice Cream Sandwich
//                 * or later, your UI must always have its own menu UI affordance if needed,
//                 * on both tablets and phones.  The ActionBar will take care of this for you.
//                 * <li> 2d drawing hardware acceleration is now turned on by default.
//                 * You can use
//                 * {@link android.R.attr#hardwareAccelerated android:hardwareAccelerated}
//                 * to turn it off if needed, although this is strongly discouraged since
//                 * it will result in poor performance on larger screen devices.
//                 * <li> The default theme for applications is now the "device default" theme:
//                 *      {@link android.R.style#Theme_DeviceDefault}. This may be the
//                 *      holo dark theme or a different dark theme defined by the specific device.
//                 *      The {@link android.R.style#Theme_Holo} family must not be modified
//                 *      for a device to be considered compatible. Applications that explicitly
//                 *      request a theme from the Holo family will be guaranteed that these themes
//                 *      will not change character within the same platform version. Applications
//                 *      that wish to blend in with the device should use a theme from the
//                 *      {@link android.R.style#Theme_DeviceDefault} family.
//                 * <li> Managed cursors can now throw an exception if you directly close
//                 * the cursor yourself without stopping the management of it; previously failures
//                 * would be silently ignored.
//                 * <li> The fadingEdge attribute on views will be ignored (fading edges is no
//                 * longer a standard part of the UI).  A new requiresFadingEdge attribute allows
//                 * applications to still force fading edges on for special cases.
//                 * <li> {@link android.content.Context#bindService Context.bindService()}
//                 * will not automatically add in {@link android.content.Context#BIND_WAIVE_PRIORITY}.
//                 * <li> App Widgets will have standard padding automatically added around
//                 * them, rather than relying on the padding being baked into the widget itself.
//                 * <li> An exception will be thrown if you try to change the type of a
//                 * window after it has been added to the window manager.  Previously this
//                 * would result in random incorrect behavior.
//                 * <li> {@link android.view.animation.AnimationSet} will parse out
//                 * the duration, fillBefore, fillAfter, repeatMode, and startOffset
//                 * XML attributes that are defined.
//                 * <li> {@link android.app.ActionBar#setHomeButtonEnabled
//                 * ActionBar.setHomeButtonEnabled()} is false by default.
//                 * </ul>
//                 */
//                return Build.VERSION.SDK_INT == ICE_CREAM_SANDWICH;
//
//            /**
//             * December 2011: Android 4.0.3.
//             */
//            case 15:
//                return Build.VERSION.SDK_INT == ICE_CREAM_SANDWICH_MR1;
//
//            /**
//             * June 2012: Android 4.1.
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li> You must explicitly request the {@link android.Manifest.permission#READ_CALL_LOG}
//             * and/or {@link android.Manifest.permission#WRITE_CALL_LOG} permissions;
//             * access to the call log is no longer implicitly provided through
//             * {@link android.Manifest.permission#READ_CONTACTS} and
//             * {@link android.Manifest.permission#WRITE_CONTACTS}.
//             * <li> {@link android.widget.RemoteViews} will throw an exception if
//             * setting an onClick handler for views being generated by a
//             * {@link android.widget.RemoteViewsService} for a collection container;
//             * previously this just resulted in a warning log message.
//             * <li> New {@link android.app.ActionBar} policy for embedded tabs:
//             * embedded tabs are now always stacked in the action bar when in portrait
//             * mode, regardless of the size of the screen.
//             * <li> {@link android.webkit.WebSettings#setAllowFileAccessFromFileURLs(boolean)
//             * WebSettings.setAllowFileAccessFromFileURLs} and
//             * {@link android.webkit.WebSettings#setAllowUniversalAccessFromFileURLs(boolean)
//             * WebSettings.setAllowUniversalAccessFromFileURLs} default to false.
//             * <li> Calls to {@link android.content.pm.PackageManager#setComponentEnabledSetting
//             * PackageManager.setComponentEnabledSetting} will now throw an
//             * IllegalArgumentException if the given component class name does not
//             * exist in the application's manifest.
//             * <li> {@link android.nfc.NfcAdapter#setNdefPushMessage
//             * NfcAdapter.setNdefPushMessage},
//             * {@link android.nfc.NfcAdapter#setNdefPushMessageCallback
//             * NfcAdapter.setNdefPushMessageCallback} and
//             * {@link android.nfc.NfcAdapter#setOnNdefPushCompleteCallback
//             * NfcAdapter.setOnNdefPushCompleteCallback} will throw
//             * IllegalStateException if called after the Activity has been destroyed.
//             * <li> Accessibility services must require the new
//             * {@link android.Manifest.permission#BIND_ACCESSIBILITY_SERVICE} permission or
//             * they will not be available for use.
//             * <li> {@link android.accessibilityservice.AccessibilityServiceInfo#FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
//             * AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS} must be set
//             * for unimportant views to be included in queries.
//             * </ul>
//             */
//            case 16:
//                return Build.VERSION.SDK_INT == JELLY_BEAN;
//
//            /**
//             * November 2012: Android 4.2, Moar jelly beans!
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li>Content Providers: The default value of {@code android:exported} is now
//             * {@code false}. See
//             * <a href="{@docRoot}guide/topics/manifest/provider-element.html#exported">
//             * the android:exported section</a> in the provider documentation for more details.</li>
//             * <li>{@link android.view.View#getLayoutDirection() View.getLayoutDirection()}
//             * can return different values than {@link android.view.View#LAYOUT_DIRECTION_LTR}
//             * based on the locale etc.
//             * <li> {@link android.webkit.WebView#addJavascriptInterface(Object, String)
//             * WebView.addJavascriptInterface} requires explicit annotations on methods
//             * for them to be accessible from Javascript.
//             * </ul>
//             */
//            case 17:
//                return Build.VERSION.SDK_INT == JELLY_BEAN_MR1;
//
//            /**
//             * July 2013: Android 4.3, the revenge of the beans.
//             */
//            case 18:
//                return Build.VERSION.SDK_INT == JELLY_BEAN_MR2;
//
//            /**
//             * October 2013: Android 4.4, KitKat, another tasty treat.
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li> The default result of
//             * {@link android.preference.PreferenceActivity#isValidFragment(String)
//             * PreferenceActivity.isValueFragment} becomes false instead of true.</li>
//             * <li> In {@link android.webkit.WebView}, apps targeting earlier versions will have
//             * JS URLs evaluated directly and any result of the evaluation will not replace
//             * the current page content.  Apps targetting KITKAT or later that load a JS URL will
//             * have the result of that URL replace the content of the current page</li>
//             * <li> {@link android.app.AlarmManager#set AlarmManager.set} becomes interpreted as
//             * an inexact value, to give the system more flexibility in scheduling alarms.</li>
//             * <li> {@link android.content.Context#getSharedPreferences(String, int)
//             * Context.getSharedPreferences} no longer allows a null name.</li>
//             * <li> {@link android.widget.RelativeLayout} changes to compute wrapped content
//             * margins correctly.</li>
//             * <li> {@link android.app.ActionBar}'s window content overlay is allowed to be
//             * drawn.</li>
//             * <li>The {@link android.Manifest.permission#READ_EXTERNAL_STORAGE}
//             * permission is now always enforced.</li>
//             * <li>Access to package-specific external storage directories belonging
//             * to the calling app no longer requires the
//             * {@link android.Manifest.permission#READ_EXTERNAL_STORAGE} or
//             * {@link android.Manifest.permission#WRITE_EXTERNAL_STORAGE}
//             * permissions.</li>
//             * </ul>
//             */
//            case 19:
//                return Build.VERSION.SDK_INT == KITKAT;
//
//            /**
//             * June 2014: Android 4.4W. KitKat for watches, snacks on the run.
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li>{@link android.app.AlertDialog} might not have a default background if the theme does
//             * not specify one.</li>
//             * </ul>
//             */
//            case 20:
//                return Build.VERSION.SDK_INT == KITKAT_WATCH;
//
////            /**
////             * Temporary until we completely switch to {@link #LOLLIPOP}.
////             * @hide
////             */
////            case 21:
////                return Build.VERSION.SDK_INT == L;
//
//            /**
//             * November 2014: Lollipop.  A flat one with beautiful shadows.  But still tasty.
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li> {@link android.content.Context#bindService Context.bindService} now
//             * requires an explicit Intent, and will throw an exception if given an implicit
//             * Intent.</li>
//             * <li> {@link android.app.Notification.Builder Notification.Builder} will
//             * not have the colors of their various notification elements adjusted to better
//             * match the new material design look.</li>
//             * <li> {@link android.os.Message} will validate that a message is not currently
//             * in use when it is recycled.</li>
//             * <li> Hardware accelerated drawing in windows will be enabled automatically
//             * in most places.</li>
//             * <li> {@link android.widget.Spinner} throws an exception if attaching an
//             * adapter with more than one item type.</li>
//             * <li> If the app is a launcher, the launcher will be available to the user
//             * even when they are using corporate profiles (which requires that the app
//             * use {@link android.content.pm.LauncherApps} to correctly populate its
//             * apps UI).</li>
//             * <li> Calling {@link android.app.Service#stopForeground Service.stopForeground}
//             * with removeNotification false will modify the still posted notification so that
//             * it is no longer forced to be ongoing.</li>
//             * <li> A {@link android.service.dreams.DreamService} must require the
//             * {@link android.Manifest.permission#BIND_DREAM_SERVICE} permission to be usable.</li>
//             * </ul>
//             */
//            case 21:
//                return Build.VERSION.SDK_INT == LOLLIPOP;
//
//            /**
//             * March 2015: Lollipop with an extra sugar coating on the outside!
//             */
//            case 22:
//                return Build.VERSION.SDK_INT == LOLLIPOP_MR1;
//
//            /**
//             * M is for Marshmallow!
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li> Runtime permissions.  Dangerous permissions are no longer granted at
//             * install time, but must be requested by the application at runtime through
//             * {@link android.app.Activity#requestPermissions}.</li>
//             * <li> Bluetooth and Wi-Fi scanning now requires holding the location permission.</li>
//             * <li> {@link android.app.AlarmManager#setTimeZone AlarmManager.setTimeZone} will fail if
//             * the given timezone is non-Olson.</li>
//             * <li> Activity transitions will only return shared
//             * elements mapped in the returned view hierarchy back to the calling activity.</li>
//             * <li> {@link android.view.View} allows a number of behaviors that may break
//             * existing apps: Canvas throws an exception if restore() is called too many times,
//             * widgets may return a hint size when returning UNSPECIFIED measure specs, and it
//             * will respect the attributes {@link android.R.attr#foreground},
//             * {@link android.R.attr#foregroundGravity}, {@link android.R.attr#foregroundTint}, and
//             * {@link android.R.attr#foregroundTintMode}.</li>
//             * <li> {@link android.view.MotionEvent#getButtonState MotionEvent.getButtonState}
//             * will no longer report {@link android.view.MotionEvent#BUTTON_PRIMARY}
//             * and {@link android.view.MotionEvent#BUTTON_SECONDARY} as synonyms for
//             * {@link android.view.MotionEvent#BUTTON_STYLUS_PRIMARY} and
//             * {@link android.view.MotionEvent#BUTTON_STYLUS_SECONDARY}.</li>
//             * <li> {@link android.widget.ScrollView} now respects the layout param margins
//             * when measuring.</li>
//             * </ul>
//             */
//            case 23:
//                return Build.VERSION.SDK_INT == M;
//
//            /**
//             * N is for Nougat.
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li> {@link android.app.DownloadManager.Request#setAllowedNetworkTypes
//             * DownloadManager.Request.setAllowedNetworkTypes}
//             * will disable "allow over metered" when specifying only
//             * {@link android.app.DownloadManager.Request#NETWORK_WIFI}.</li>
//             * <li> {@link android.app.DownloadManager} no longer allows access to raw
//             * file paths.</li>
//             * <li> {@link android.app.Notification.Builder#setShowWhen
//             * Notification.Builder.setShowWhen}
//             * must be called explicitly to have the time shown, and various other changes in
//             * {@link android.app.Notification.Builder Notification.Builder} to how notifications
//             * are shown.</li>
//             * <li>{@link android.content.Context#MODE_WORLD_READABLE} and
//             * {@link android.content.Context#MODE_WORLD_WRITEABLE} are no longer supported.</li>
//             * <li>{@link android.os.FileUriExposedException} will be thrown to applications.</li>
//             * <li>Applications will see global drag and drops as per
//             * {@link android.view.View#DRAG_FLAG_GLOBAL}.</li>
//             * <li>{@link android.webkit.WebView#evaluateJavascript WebView.evaluateJavascript}
//             * will not persist state from an empty WebView.</li>
//             * <li>{@link android.animation.AnimatorSet} will not ignore calls to end() before
//             * start().</li>
//             * <li>{@link android.app.AlarmManager#cancel(android.app.PendingIntent)
//             * AlarmManager.cancel} will throw a NullPointerException if given a null operation.</li>
//             * <li>{@link android.app.FragmentManager} will ensure fragments have been created
//             * before being placed on the back stack.</li>
//             * <li>{@link android.app.FragmentManager} restores fragments in
//             * {@link android.app.Fragment#onCreate Fragment.onCreate} rather than after the
//             * method returns.</li>
//             * <li>{@link android.R.attr#resizeableActivity} defaults to true.</li>
//             * <li>{@link android.graphics.drawable.AnimatedVectorDrawable} throws exceptions when
//             * opening invalid VectorDrawable animations.</li>
//             * <li>{@link android.view.ViewGroup.MarginLayoutParams} will no longer be dropped
//             * when converting between some types of layout params (such as
//             * {@link android.widget.LinearLayout.LayoutParams LinearLayout.LayoutParams} to
//             * {@link android.widget.RelativeLayout.LayoutParams RelativeLayout.LayoutParams}).</li>
//             * <li>Your application processes will not be killed when the device density changes.</li>
//             * <li>Drag and drop. After a view receives the
//             * {@link android.view.DragEvent#ACTION_DRAG_ENTERED} event, when the drag shadow moves into
//             * a descendant view that can accept the data, the view receives the
//             * {@link android.view.DragEvent#ACTION_DRAG_EXITED} event and won’t receive
//             * {@link android.view.DragEvent#ACTION_DRAG_LOCATION} and
//             * {@link android.view.DragEvent#ACTION_DROP} events while the drag shadow is within that
//             * descendant view, even if the descendant view returns <code>false</code> from its handler
//             * for these events.</li>
//             * </ul>
//             */
//            case 24:
//                return Build.VERSION.SDK_INT == N;
//
//            /**
//             * N MR1: Nougat++.
//             */
//            case 25:
//                return Build.VERSION.SDK_INT == N_MR1;
//
//            /**
//             * O.
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li><a href="{@docRoot}about/versions/oreo/background.html">Background execution limits</a>
//             * are applied to the application.</li>
//             * <li>The behavior of AccountManager's
//             * {@link android.accounts.AccountManager#getAccountsByType},
//             * {@link android.accounts.AccountManager#getAccountsByTypeAndFeatures}, and
//             * {@link android.accounts.AccountManager#hasFeatures} has changed as documented there.</li>
//             * <li>{@link android.app.ActivityManager.RunningAppProcessInfo#IMPORTANCE_PERCEPTIBLE_PRE_26}
//             * is now returned as
//             * {@link android.app.ActivityManager.RunningAppProcessInfo#IMPORTANCE_PERCEPTIBLE}.</li>
//             * <li>The {@link android.app.NotificationManager} now requires the use of notification
//             * channels.</li>
//             * <li>Changes to the strict mode that are set in
//             * {@link Application#onCreate Application.onCreate} will no longer be clobbered after
//             * that function returns.</li>
//             * <li>A shared library apk with native code will have that native code included in
//             * the library path of its clients.</li>
//             * <li>{@link android.content.Context#getSharedPreferences Context.getSharedPreferences}
//             * in credential encrypted storage will throw an exception before the user is unlocked.</li>
//             * <li>Attempting to retrieve a {@link Context#FINGERPRINT_SERVICE} on a device that
//             * does not support that feature will now throw a runtime exception.</li>
//             * <li>{@link android.app.Fragment} will stop any active view animations when
//             * the fragment is stopped.</li>
//             * <li>Some compatibility code in Resources that attempts to use the default Theme
//             * the app may be using will be turned off, requiring the app to explicitly request
//             * resources with the right theme.</li>
//             * <li>{@link android.content.ContentResolver#notifyChange ContentResolver.notifyChange} and
//             * {@link android.content.ContentResolver#registerContentObserver
//             * ContentResolver.registerContentObserver}
//             * will throw a SecurityException if the caller does not have permission to access
//             * the provider (or the provider doesn't exit); otherwise the call will be silently
//             * ignored.</li>
//             * <li>{@link android.hardware.camera2.CameraDevice#createCaptureRequest
//             * CameraDevice.createCaptureRequest} will enable
//             * {@link android.hardware.camera2.CaptureRequest#CONTROL_ENABLE_ZSL} by default for
//             * still image capture.</li>
//             * <li>WallpaperManager's {@link android.app.WallpaperManager#getWallpaperFile},
//             * {@link android.app.WallpaperManager#getDrawable},
//             * {@link android.app.WallpaperManager#getFastDrawable},
//             * {@link android.app.WallpaperManager#peekDrawable}, and
//             * {@link android.app.WallpaperManager#peekFastDrawable} will throw an exception
//             * if you can not access the wallpaper.</li>
//             * <li>The behavior of
//             * {@link android.hardware.usb.UsbDeviceConnection#requestWait UsbDeviceConnection.requestWait}
//             * is modified as per the documentation there.</li>
//             * <li>{@link StrictMode.VmPolicy.Builder#detectAll StrictMode.VmPolicy.Builder.detectAll}
//             * will also enable {@link StrictMode.VmPolicy.Builder#detectContentUriWithoutPermission}
//             * and {@link StrictMode.VmPolicy.Builder#detectUntaggedSockets}.</li>
//             * <li>{@link StrictMode.ThreadPolicy.Builder#detectAll StrictMode.ThreadPolicy.Builder.detectAll}
//             * will also enable {@link StrictMode.ThreadPolicy.Builder#detectUnbufferedIo}.</li>
//             * <li>{@link android.provider.DocumentsContract}'s various methods will throw failure
//             * exceptions back to the caller instead of returning null.
//             * <li>{@link View#hasFocusable View.hasFocusable} now includes auto-focusable views.</li>
//             * <li>{@link android.view.SurfaceView} will no longer always change the underlying
//             * Surface object when something about it changes; apps need to look at the current
//             * state of the object to determine which things they are interested in have changed.</li>
//             * <li>{@link android.view.WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY} must be
//             * used for overlay windows, other system overlay window types are not allowed.</li>
//             * <li>{@link android.view.ViewTreeObserver#addOnDrawListener
//             * ViewTreeObserver.addOnDrawListener} will throw an exception if called from within
//             * onDraw.</li>
//             * <li>{@link android.graphics.Canvas#setBitmap Canvas.setBitmap} will no longer preserve
//             * the current matrix and clip stack of the canvas.</li>
//             * <li>{@link android.widget.ListPopupWindow#setHeight ListPopupWindow.setHeight}
//             * will throw an exception if a negative height is supplied.</li>
//             * <li>{@link android.widget.TextView} will use internationalized input for numbers,
//             * dates, and times.</li>
//             * <li>{@link android.widget.Toast} must be used for showing toast windows; the toast
//             * window type can not be directly used.</li>
//             * <li>{@link android.net.wifi.WifiManager#getConnectionInfo WifiManager.getConnectionInfo}
//             * requires that the caller hold the location permission to return BSSID/SSID</li>
//             * <li>{@link android.net.wifi.p2p.WifiP2pManager#requestPeers WifiP2pManager.requestPeers}
//             * requires the caller hold the location permission.</li>
//             * <li>{@link android.R.attr#maxAspectRatio} defaults to 0, meaning there is no restriction
//             * on the app's maximum aspect ratio (so it can be stretched to fill larger screens).</li>
//             * <li>{@link android.R.attr#focusable} defaults to a new state ({@code auto}) where it will
//             * inherit the value of {@link android.R.attr#clickable} unless explicitly overridden.</li>
//             * <li>A default theme-appropriate focus-state highlight will be supplied to all Views
//             * which don't provide a focus-state drawable themselves. This can be disabled by setting
//             * {@link android.R.attr#defaultFocusHighlightEnabled} to false.</li>
//             * </ul>
//             */
//            case 26:
//                return Build.VERSION.SDK_INT == O;
//
//            /**
//             * O MR1.
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li>Apps exporting and linking to apk shared libraries must explicitly
//             * enumerate all signing certificates in a consistent order.</li>
//             * <li>{@link android.R.attr#screenOrientation} can not be used to request a fixed
//             * orientation if the associated activity is not fullscreen and opaque.</li>
//             * </ul>
//             */
//            case 27:
//                return Build.VERSION.SDK_INT == O_MR1;
//
//            /**
//             * P.
//             *
//             * <p>Applications targeting this or a later release will get these
//             * new changes in behavior:</p>
//             * <ul>
//             * <li>{@link android.app.Service#startForeground Service.startForeground} requires
//             * that apps hold the permission
//             * {@link android.Manifest.permission#FOREGROUND_SERVICE}.</li>
//             * <li>{@link android.widget.LinearLayout} will always remeasure weighted children,
//             * even if there is no excess space.</li>
//             * </ul>
//             */
//            case 28:
//                return Build.VERSION.SDK_INT == P;
//
//            default:
//                throw MException.get(EProdException.SWITCH_MISSING_CASE, TAG);
//        }
    }

    /**
     * LOG, TOAST
     */
    // ==============================================================================================
    public static final String MY_PULSE = "MY_PULSE";

    public static void logToastNamePid(Context context, String msg) {
        toastNamePid(context, msg);
        logNamePid(context, msg);
    }

    public static void logNamePid(String TAG, String msg) {
        Log.d(makeNamePid(TAG), msg);
    }

    public static void logNamePid(Context context, String msg) {
        Log.d(makeNamePid(context), msg);
    }

    public static void logNamePid(Context context, String TAG, String method) {
        Log.d(makeNamePid(context), TAG + ": " + method);
    }

    public static void logNamePid(Context context, String TAG, String method, String msg) {
        Log.d(makeNamePid(context), TAG + ": " + method + "_" + msg);
    }

    public static void toastNamePid(Context context, String msg) {
        msg = msg + " : " + makeNamePid(context);
        showToast(context, msg);
    }

    public static void toastNamePid(Context context, int resourceId) {
        toastNamePid(context, context.getResources().getString(resourceId));
    }

    public static void showToast(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    public static void showToastLong(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
    }

    public static void showToast(Context context, int resourceId) {
        showToast(context, context.getResources().getString(resourceId));
    }

    @NonNull
    private static String makeNamePid(Context context) {
        return getNameAndPid(context.getClass().getSimpleName());
    }

    private static String makeNamePid(String TAG) {
        return getNameAndPid(TAG);
    }

    private static String getNameAndPid(String name) {
        String pid;
        try {
            pid = String.valueOf(android.os.Process.myPid());
        } catch (Exception e) {
            pid = "UNKNOWN";
        }
        String threadId;
        try {
            threadId = String.valueOf(Thread.currentThread().getId());
        } catch (Exception e) {
            threadId = "UNKNOWN";
        }
        String fullTime = String.valueOf(System.currentTimeMillis());
        String time = fullTime.substring(Math.max(0, fullTime.length() - 5));
//        time = fullTime;
        return MY_PULSE + " " + time + "-" + pid + "[" + threadId + "]: " + name;
    }


    /**
     * MISC
     */
    // ==============================================================================================
    public static void threadSleep(int mSecs) {
        try {
            Thread.sleep(mSecs);
        } catch (InterruptedException e) {
            // Restore interrupt status.
            Thread.currentThread().interrupt();
        }
    }

    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd = new BigDecimal(Double.toString(value));
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    @Nullable
    public static String[] joinStringArraysUnique(@Nullable String[]... listOfStringArrays) {
//        return joinArraysUnique(listOfStringArrays);

        if (listOfStringArrays == null)
            return null;

        ArrayList<String> arrayList = new ArrayList<>();
        for (String[] stringArr : listOfStringArrays)
            for (String s : stringArr)
                if (!arrayList.contains(s))
                    arrayList.add(s);

        if (arrayList.size() == 0)
            return null;

        String[] problemArray = new String[arrayList.size()];
        for (int i = 0; i < arrayList.size(); i++)
            problemArray[i] = arrayList.get(i);

        return problemArray;
    }

    /**
     * check if app is being tested and with what runner
     * https://stackoverflow.com/questions/6776689/is-it-possible-to-find-out-if-an-android-application-runs-as-part-of-an-instrume
     */
    public static boolean isRobolectricTest() {
        String device = Build.DEVICE;
        String product = Build.PRODUCT;

        if (device == null)
            device = "";

        if (product == null)
            product = "";

        return device.equals("robolectric") && product.equals("robolectric");
    }

    /**
     * Checks if <code>packet</code> is of type <tt>POSITION_REPORT</tt> - which is response to
     * server <tt>singlePositionRequest</tt>.
     * <br><br>
     * If the <tt>Packet</tt> results from server's <tt>singlePositionRequest</tt> and the
     * <tt>Location</tt> is <tt>null</tt> then it makes no sense to send the packet.
     * <br>In such situation {@link MainLoop} should have scheduled
     * <tt>{@link EventReport}-{@link EEventReport#LOCATING_UNAVAILABLE}
     * informing the office that getting
     * fresh location is impossible at the moment.
     *
     * @param packet <tt>{@link PacketToServer}</tt> to check for type
     * @return <tt>true</tt>: packet that should deliver fresh <tt>{@link Position}</tt> to server
     */
    public static boolean isPositionRequest(PacketToServer packet) {
        return packet.getEPacketToServer().equals(EPacketToServer.POSITION_REPORT);
    }

    public static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("sdk_gphone")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk".equals(Build.PRODUCT)
                || Build.PRODUCT.contains("sdk_gphone");
    }

//    @Nullable
//    private static <T> T[] joinArraysUnique(@Nullable T[]... listOfArrays) {
//        if (listOfArrays == null)
//            return null;
//
//        ArrayList<T> arrayList = new ArrayList<>();
//
//        for (T[] stringArr : listOfArrays)
//            for (T s : stringArr)
//                if (!arrayList.contains(s))
//                    arrayList.add(s);
//
//        if (arrayList.size() == 0)
//            return null;
//
//        //noinspection unchecked
//        T[] result = new T[arrayList.size()]{};
//
//        return (T[]) arrayList.toArray();
//    }
}
