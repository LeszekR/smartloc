package com.dominik.testapplication;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private TextView servicesStatusTextView;
    private Button servicesStartButton;
    private Button servicesStopButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        servicesStatusTextView = (TextView) findViewById(R.id.servicesStatusTextView);
        servicesStartButton = (Button) findViewById(R.id.servicesStartButton);
        servicesStopButton = (Button) findViewById(R.id.servicesStopButton);

        // Dodanie listenerów do przycisków
        servicesStartButton.setOnClickListener(servicesStartListener);
        servicesStopButton.setOnClickListener(servicesStopListener);
    }

    // Utworzenie anonimowej klasy implementującej interfejs OnClickListener
    View.OnClickListener servicesStartListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            Intent firstServiceIntent = new Intent(MainActivity.this, FirstService.class);
            Intent secondServiceIntent = new Intent(MainActivity.this, SecondService.class);
            startService(firstServiceIntent);
            startService(secondServiceIntent);
            servicesStatusTextView.setText(R.string.services_status_active);
        }
    };

    // Utworzenie anonimowej klasy implementującej interfejs OnClickListener
    View.OnClickListener servicesStopListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            Intent firstServiceIntent = new Intent(MainActivity.this, FirstService.class);
            Intent secondServiceIntent = new Intent(MainActivity.this, SecondService.class);
            stopService(firstServiceIntent);
            stopService(secondServiceIntent);
            servicesStatusTextView.setText(R.string.services_status_inactive);
        }
    };
}