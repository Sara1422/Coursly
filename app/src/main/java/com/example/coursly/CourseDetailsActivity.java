package com.example.coursly;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class CourseDetailsActivity extends AppCompatActivity {

    TextView tvTitle, tvInfo, tvDescription, tvStatus;
    Button btnBuy, btnComplete, btnRemove, btnBack;

    DatabaseHelper db;
    Intent intent2;
    int userId, courseId;
    String userName, courseTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_details);

        tvTitle = (TextView) findViewById(R.id.tvTitle);
        tvInfo = (TextView) findViewById(R.id.tvInfo);
        tvDescription = (TextView) findViewById(R.id.tvDescription);
        tvStatus = (TextView) findViewById(R.id.tvStatus);
        btnBuy = (Button) findViewById(R.id.btnBuy);
        btnComplete = (Button) findViewById(R.id.btnComplete);
        btnRemove = (Button) findViewById(R.id.btnRemove);
        btnBack = (Button) findViewById(R.id.btnBack);

        db = new DatabaseHelper(this);
        intent2 = new Intent();

        userId = getIntent().getExtras().getInt("userId");
        userName = getIntent().getExtras().getString("userName");
        courseId = getIntent().getExtras().getInt("courseId");

        showCourse();
        showStatus();

        btnBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String status = db.getStatus(userId, courseId);
                if (!status.equals("")) {
                    Toast.makeText(getApplicationContext(),
                            "You already own this course", Toast.LENGTH_SHORT).show();
                } else {
                    boolean bought = db.buyCourse(userId, courseId);
                    if (bought) {
                        Toast.makeText(getApplicationContext(),
                                "Course bought successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getApplicationContext(),
                                "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                    }
                    showStatus();
                }
            }
        });

        btnComplete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String status = db.getStatus(userId, courseId);
                if (status.equals("")) {
                    Toast.makeText(getApplicationContext(),
                            "Buy the course first", Toast.LENGTH_SHORT).show();
                } else if (status.equals("Completed")) {
                    Toast.makeText(getApplicationContext(),
                            "You already completed this course", Toast.LENGTH_SHORT).show();
                } else {
                    db.completeCourse(userId, courseId);
                    showStatus();
                    showCertificate();
                }
            }
        });

        btnRemove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String status = db.getStatus(userId, courseId);
                if (status.equals("")) {
                    Toast.makeText(getApplicationContext(),
                            "This course is not in My Courses", Toast.LENGTH_SHORT).show();
                } else {
                    db.removeCourse(userId, courseId);
                    Toast.makeText(getApplicationContext(),
                            "Course removed from My Courses", Toast.LENGTH_SHORT).show();
                    showStatus();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setResult(RESULT_OK, intent2);
                finish();
            }
        });
    }

    public void showCourse() {
        Cursor cursor = db.getCourse(courseId);
        if (cursor.moveToFirst()) {
            courseTitle = cursor.getString(1);
            tvTitle.setText(courseTitle);
            tvInfo.setText("Category: " + cursor.getString(2)
                    + "\nLevel: " + cursor.getString(3)
                    + "\nDuration: " + cursor.getInt(4) + " hours"
                    + "\nPrice: " + cursor.getInt(5) + " SAR");
            tvDescription.setText(cursor.getString(6));
        }
        cursor.close();
    }

    public void showStatus() {
        String status = db.getStatus(userId, courseId);
        if (status.equals("")) {
            tvStatus.setText("Status: Not bought yet");
        } else if (status.equals("Completed")) {
            tvStatus.setText("Status: Completed - certificate earned");
        } else {
            tvStatus.setText("Status: " + status);
        }
    }

    public void showCertificate() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(true);
        builder.setTitle("Certificate of Completion");
        builder.setMessage("This certifies that " + userName
                + " has successfully completed the course:\n\n" + courseTitle
                + "\n\nCoursly");
        builder.show();
    }
}

