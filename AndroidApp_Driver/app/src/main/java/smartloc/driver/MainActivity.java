package smartloc.driver;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.content.SharedPreferences;
import android.widget.Toast;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("smartloc.driver", MODE_PRIVATE);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (prefs.getBoolean("firstRun", true)) {
            // todo: create dialog

            prefs.edit().putBoolean("firstRun", false).apply();
        }
    }

    public void buttonPLOnClick(View view) {
        Toast.makeText(this, "NOT IMPLEMENTED PL", Toast.LENGTH_SHORT).show();
    }

    public void buttonEnOnClick(View view) {
        Toast.makeText(this, "NOT IMPLEMENTED EN", Toast.LENGTH_SHORT).show();
    }

    public void buttonFrOnClick(View view) {
        Toast.makeText(this, "NOT IMPLEMENTED FR", Toast.LENGTH_SHORT).show();
    }

    public void buttonDeOnClick(View view) {
        Toast.makeText(this, "NOT IMPLEMENTED DE", Toast.LENGTH_SHORT).show();
    }

    public void buttonPresentOrderOnClick(View view) {
        startActivity(new Intent(this, PresentOrderActivity.class));
    }

    public void buttonAllOrdersOnClick(View view) {
        startActivity(new Intent(this, AllOrdersActivity.class));
    }

    public void buttonDrivingStyleOnClick(View view) {
        startActivity(new Intent(this, DrivingStyleActivity.class));
    }

    public void buttonGPSOnClick(View view) {
    }

    public void buttonExitOnClick(View view) {
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(1);
    }
}
