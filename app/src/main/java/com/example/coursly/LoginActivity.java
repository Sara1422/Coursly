package com.example.coursly;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Activity 1: Login and Create Account
public class LoginActivity extends AppCompatActivity {

    EditText edName, edEmail, edPassword;
    Button btnLogin, btnRegister;
    DatabaseHelper db;
    Intent intent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Link the Java variables with the views in activity_login.xml
        edName = (EditText) findViewById(R.id.edName);
        edEmail = (EditText) findViewById(R.id.edEmail);
        edPassword = (EditText) findViewById(R.id.edPassword);
        btnLogin = (Button) findViewById(R.id.btnLogin);
        btnRegister = (Button) findViewById(R.id.btnRegister);

        db = new DatabaseHelper(this);
        intent = new Intent(this, CoursesActivity.class);

        // Login button handler
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = edEmail.getText().toString().trim();
                String password = edPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getApplicationContext(),
                            "Please enter your email and password", Toast.LENGTH_SHORT).show();
                } else {
                    Cursor cursor = db.checkLogin(email, password);
                    if (cursor.getCount() == 0) {
                        Toast.makeText(getApplicationContext(),
                                "Wrong email or password", Toast.LENGTH_SHORT).show();
                    } else {
                        cursor.moveToFirst();
                        int userId = cursor.getInt(0);
                        String userName = cursor.getString(1);

                        // Send the user's id and name to the Courses activity
                        intent.putExtra("userId", userId);
                        intent.putExtra("userName", userName);
                        edPassword.setText("");
                        startActivity(intent);
                    }
                    cursor.close();
                }
            }
        });

        // Create Account button handler
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = edName.getText().toString().trim();
                String email = edEmail.getText().toString().trim();
                String password = edPassword.getText().toString().trim();

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getApplicationContext(),
                            "Please fill in your name, email and password", Toast.LENGTH_SHORT).show();
                } else if (!email.contains("@") || !email.contains(".")) {
                    Toast.makeText(getApplicationContext(),
                            "Please enter a valid email", Toast.LENGTH_SHORT).show();
                } else if (password.length() < 6) {
                    Toast.makeText(getApplicationContext(),
                            "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                } else if (db.emailExists(email)) {
                    Toast.makeText(getApplicationContext(),
                            "This email already has an account", Toast.LENGTH_SHORT).show();
                } else {
                    boolean inserted = db.insertUser(name, email, password);
                    if (inserted) {
                        Toast.makeText(getApplicationContext(),
                                "Account created, you can login now", Toast.LENGTH_SHORT).show();
                        edName.setText("");
                    } else {
                        Toast.makeText(getApplicationContext(),
                                "Account was not created, try again", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}
