package smartloc.driver.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import smartloc.driver.Main;
import smartloc.driver.R;

public abstract class WebViewActivity extends AppCompatActivity {
    //Data
    private static WebViewActivity activeActivity;
    private static Animation fadeInAnimation;
    private String previousWebViewContents;

    //This can't be a generic method because Java is a ridiculously stupid language
    public static void rebuildMessagesViewInActiveActivity(Class type) {
        if( activeActivity != null && activeActivity.getClass() == type )
            activeActivity.rebuildMessagesView(false);
    }

    protected abstract int getWebViewId();
    protected abstract String getWebViewContents();

    protected boolean scrollToBottomInitially() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if( fadeInAnimation == null )
            fadeInAnimation = AnimationUtils.loadAnimation(Main.getInstance(), R.anim.fade_in);
    }

    @Override
    protected void onResume() {
        super.onResume();

        activeActivity = this;
        rebuildMessagesView(true);
    }

    @Override
    protected void onPause() {
        super.onPause();

        activeActivity = null;
    }

    protected void doWebViewInit() {
        WebView webView = (WebView)findViewById(getWebViewId());

        webView.setBackgroundColor(Color.TRANSPARENT);
        rebuildMessagesView(true);
    }

    protected void rebuildMessagesView(final boolean useAnimation) {
        //TODO: HACK
        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {

                String newContents = getWebViewContents();

                if(!newContents.equals(previousWebViewContents)) {
                    WebView webView = (WebView) findViewById(R.id.web_view_messages);
                    webView.loadDataWithBaseURL(null, newContents, "text/html", "utf-8", null);

                    if( useAnimation )
                        webView.setVisibility(View.INVISIBLE);

                    previousWebViewContents = newContents;

                    // scroll to bottom
                    if( scrollToBottomInitially() ) {
                        webView.setWebViewClient(new WebViewClient() {
                            @Override
                            public void onPageFinished(WebView view, String url) {
                                view.scrollTo(0, Integer.MAX_VALUE);

                                if (useAnimation) {
                                    view.setVisibility(View.VISIBLE);
                                    view.startAnimation(fadeInAnimation);
                                }
                            }
                        });
                    }
                }
            }
        });
    }
}
