package com.example.uppgiftett;

import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    // Variabler för UI
    TextView xValue, yValue, zValue, textValue;
    ImageView myImage;
    ProgressBar myTiltBar;
    Button changeValueBtn;

    // Variabler för sensorer
    SensorManager sensorManager;
    Sensor accelerometer;
    Sensor gyroscope;
    Sensor rotationSensor;

    //Variabler string
    String acc = "Acceleration";
    String gyro = "Gyroscope";

    //shake
    private static final float SHAKE_THRESHOLD = 12.0f;
    private long shakeTimer = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Sätter content
        setContentView(R.layout.activity_main);

        //Hämta x,y,z från viewImage
        xValue = findViewById(R.id.xValue);
        yValue = findViewById(R.id.yValue);
        zValue = findViewById(R.id.zValue);

        //Hämta textView för om det är acceleration eller Gryoscope
        textValue = findViewById(R.id.valueText);

        //Hämta image
        myImage = findViewById(R.id.myImage);

        //Sätter upp SensorManager
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);

        //Hämta progressbar
        myTiltBar = findViewById(R.id.tiltBar);
        myTiltBar.setProgress(50);

        //Hämta change value knappen
        changeValueBtn = findViewById(R.id.changeValueBtn);

        //Sätter upp regler vid start av app
        changeValueBtn.setText(gyro);
        myTiltBar.setVisibility(View.GONE);
        textValue.setText(acc);

        //Eventlistner för knappen
        changeValueBtn.setOnClickListener(v -> {
            if (changeValueBtn.getText().toString().equals(gyro)) {
                changeValueBtn.setText(acc);
                textValue.setText(gyro);
                myTiltBar.setVisibility(View.VISIBLE);
            } else {
                changeValueBtn.setText(gyro);
                textValue.setText(acc);
                myTiltBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        //hämtar info om det är accelerometer eller gyroscope
        String currentMode = textValue.getText().toString();

        //kollar vad det är för sensor, samt om användare vill se accelerometer
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER && currentMode.equals(acc)) {
            //sätter x,y,z värdet till x,y,z i sensor
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            //lägger in det i view
            xValue.setText("X: " + x);
            yValue.setText("Y: " + y);
            zValue.setText("Z: " + z);

            //Räknar hur mycket mobilen rör sig i gravitationen, alltså tar fram hur mycket den skakar.
            double acceleration = Math.sqrt(x*x + y*y + z*z) - SensorManager.GRAVITY_EARTH;

            //Rotering för bilden
            float zRotation = -90 + (float) Math.toDegrees(Math.atan2(y, x));
            myImage.setRotation(zRotation);

            if(x<1){
                changeValueBtn.setBackgroundColor(Color.GREEN);
            }
            if(x>-1)
            {
                changeValueBtn.setBackgroundColor(Color.RED);
            }

            //Om acceleration är större än 12f så körs nedan, alltså ändrar bild samt gör en toast där det står "shaking"
            if (acceleration > SHAKE_THRESHOLD) {
                long currentTime = System.currentTimeMillis();
                if (currentTime - shakeTimer > 500) {
                    shakeTimer = currentTime;
                    myImage.setImageResource(R.drawable.pukeemoji);
                }
                myImage.postDelayed(() -> myImage.setImageResource(R.drawable.smile), 3000);
                Toast.makeText(this, "SHAKING", Toast.LENGTH_SHORT).show();
            }
        }

        //Ändrar x,y,z värden till typ Gyroscope samt kollar om current mode är gyroscope
        else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE && currentMode.equals(gyro)) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            xValue.setText("X: " + x);
            yValue.setText("Y: " + y);
            zValue.setText("Z: " + z);

            //sätter ett värde i progressbar som motsvara hur mycket ändring i z värdet som sker. Alltså hur mycket man lutar telefonen.
            int progress = (int) ((z + 5) / 10 * 100);
            if (progress < 0) progress = 0;
            if (progress > 100) progress = 100;

            myTiltBar.setProgress(progress);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        if (gyroscope != null) {
            sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
}
