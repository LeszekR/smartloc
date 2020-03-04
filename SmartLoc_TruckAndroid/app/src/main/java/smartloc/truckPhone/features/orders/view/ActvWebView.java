package smartloc.truckPhone.features.orders.view;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import javax.inject.Inject;

import androidx.annotation.NonNull;
import smartloc.truckPhone.R;
import smartloc.truckPhone.globals.components.activityComponents.BaseActivity;
import smartloc.truckPhone.utils.GlobalJavascriptInterface;


//==================================================================================================
public abstract class ActvWebView extends BaseActivity {

    //Data
    private static Animation fadeInAnimation;
    private String previousWebViewContents;

    @Inject GlobalJavascriptInterface globalJavascriptInterface;


    // ABSTRACT
    //==============================================================================================
    protected abstract int getWebViewId();
    @NonNull
    protected abstract String getWebViewContents();
    protected boolean scrollToBottomInitially() {
        return false;
    }


    // PUBLIC
    //==============================================================================================
    public static void rebuildWebViewInCurrentActivity(Class type) {
        BaseActivity currentActivity = getCurrentActivity();

        if (currentActivity != null && currentActivity.getClass() == type)
            ((ActvWebView) currentActivity).rebuildWebView(false);
    }


    // PROTECTED
    //==============================================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (fadeInAnimation == null)
            fadeInAnimation = AnimationUtils.loadAnimation(main, R.anim.fade_in);

        doWebViewInit();
    }

    //----------------------------------------------------------------------------------------------
    @Override
    protected void onResume() {
        super.onResume();

        rebuildWebView(true);
    }

    //----------------------------------------------------------------------------------------------
    protected void rebuildWebView(final boolean useAnimation) {
        //TODO: HACK
        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {

                String newContents = getWebViewContents();

                if (!newContents.equals(previousWebViewContents)) {
                    WebView webView = findViewById(getWebViewId());

                    if (useAnimation)
                        webView.setVisibility(View.INVISIBLE);

                    webView.loadDataWithBaseURL("file:///android_asset/", newContents, "text/html", "utf-8", null);

                    // we need to do this in many places, because WebView is weird
                    if (scrollToBottomInitially())
                        webView.scrollTo(0, Integer.MAX_VALUE);

                    previousWebViewContents = newContents;
                }
            }
        });
    }


    // PRIVATE
    //==============================================================================================
    private void doWebViewInit() {
        WebView webView = findViewById(getWebViewId());

        webView.setBackgroundColor(Color.TRANSPARENT);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(@NonNull WebView view, String url) {
                super.onPageFinished(view, url);

                // we need to do this in many places, because WebView is weird
                if (scrollToBottomInitially())
                    view.scrollTo(0, Integer.MAX_VALUE);

                if (view.getVisibility() == View.INVISIBLE) {
                    view.setVisibility(View.VISIBLE);
                    view.startAnimation(fadeInAnimation);
                }
            }

            @Override
            public void onPageCommitVisible(@NonNull WebView view, String url) {
                super.onPageCommitVisible(view, url);

                // we need to do this in many places, because WebView is weird
                if (scrollToBottomInitially())
                    view.scrollTo(0, Integer.MAX_VALUE);
            }
        });

        WebSettings settings = webView.getSettings();
        // TODO solve XSS vulnerabilities
        settings.setJavaScriptEnabled(true);

        // TODO - what is it for? If needed - solve : it will not work in minSdk < 17
        webView.addJavascriptInterface(
                globalJavascriptInterface,
                GlobalJavascriptInterface.NAME_IN_JAVASCRIPT);

        rebuildWebView(true);
    }
}
