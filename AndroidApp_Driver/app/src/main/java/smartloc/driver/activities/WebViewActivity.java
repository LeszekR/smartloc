package smartloc.driver.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.ClientCertRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import smartloc.driver.GlobalJavascriptInterface;
import smartloc.driver.Main;
import smartloc.driver.R;

public abstract class WebViewActivity extends AppCompatActivity {
    //Data
    private static WebViewActivity activeActivity;
    private static Animation fadeInAnimation;
    private String previousWebViewContents;

    public static void rebuildWebViewInActiveActivity(Class type) {
        if (activeActivity != null && activeActivity.getClass() == type)
            activeActivity.rebuildWebView(false);
    }

    protected abstract int getWebViewId();

    protected abstract String getWebViewContents();

    protected boolean scrollToBottomInitially() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (fadeInAnimation == null)
            fadeInAnimation = AnimationUtils.loadAnimation(Main.getInstance(), R.anim.fade_in);
    }

    @Override
    protected void onResume() {
        super.onResume();

        activeActivity = this;
        rebuildWebView(true);
    }

    @Override
    protected void onPause() {
        super.onPause();

        activeActivity = null;
    }

    protected void doWebViewInit() {
        WebView webView = (WebView) findViewById(getWebViewId());

        webView.setBackgroundColor(Color.TRANSPARENT);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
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
            public void onPageCommitVisible(WebView view, String url) {
                super.onPageCommitVisible(view, url);

                // we need to do this in many places, because WebView is weird
                if (scrollToBottomInitially())
                    view.scrollTo(0, Integer.MAX_VALUE);
            }
        });

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);

        webView.addJavascriptInterface(Main.getInstance().getJavascriptInterface(),
                GlobalJavascriptInterface.NAME_IN_JAVASCRIPT);

        rebuildWebView(true);
    }

    protected void rebuildWebView(final boolean useAnimation) {
        //TODO: HACK
        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {

                String newContents = getWebViewContents();

                if (!newContents.equals(previousWebViewContents)) {
                    WebView webView = (WebView) findViewById(getWebViewId());

                    if (useAnimation)
                        webView.setVisibility(View.INVISIBLE);

                    webView.loadDataWithBaseURL(null, newContents, "text/html", "utf-8", null);

                    // we need to do this in many places, because WebView is weird
                    if (scrollToBottomInitially())
                        webView.scrollTo(0, Integer.MAX_VALUE);

                    previousWebViewContents = newContents;
                }
            }
        });
    }
}
