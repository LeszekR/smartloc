package smartloc.driver.activities;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;

import smartloc.driver.Main;

public abstract class BaseActivity extends AppCompatActivity {
    //Working vars
    private static BaseActivity currentActivity;

    //Getters
    public static BaseActivity getCurrentActivity() {
        return currentActivity;
    }

    protected abstract int getLayoutID();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutID());

        Main.getInstance().onActivityCreated(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        currentActivity = this;
        Main.getInstance().onActivityResumed(this);
    }

    @Override
    protected void onPause() {
        super.onPause();

        currentActivity = null;
    }
}
