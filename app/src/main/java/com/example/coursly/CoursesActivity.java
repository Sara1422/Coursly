package com.example.coursly;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

// Activity 2: the list of courses with category filter, search and "My courses"
public class CoursesActivity extends AppCompatActivity {

    TextView tvWelcome;
    RadioButton rdbAll, rdbProgramming, rdbWeb, rdbDesign, rdbAI;
    EditText edSearch;
    Button btnSearch, btnDetails, btnLogout;
    CheckBox chkMyCourses;
    ListView lvCourses;

    DatabaseHelper db;
    Intent intent;
    int userId;
    String userName;
    String category = "%";                              // "%" means all categories
    ArrayList<Integer> courseIds = new ArrayList<Integer>();  // id of each course in the list

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);

        tvWelcome = (TextView) findViewById(R.id.tvWelcome);
        rdbAll = (RadioButton) findViewById(R.id.rdbAll);
        rdbProgramming = (RadioButton) findViewById(R.id.rdbProgramming);
        rdbWeb = (RadioButton) findViewById(R.id.rdbWeb);
        rdbDesign = (RadioButton) findViewById(R.id.rdbDesign);
        rdbAI = (RadioButton) findViewById(R.id.rdbAI);
        edSearch = (EditText) findViewById(R.id.edSearch);
        btnSearch = (Button) findViewById(R.id.btnSearch);
        btnDetails = (Button) findViewById(R.id.btnDetails);
        btnLogout = (Button) findViewById(R.id.btnLogout);
        chkMyCourses = (CheckBox) findViewById(R.id.chkMyCourses);
        lvCourses = (ListView) findViewById(R.id.lvCourses);

        db = new DatabaseHelper(this);
        intent = new Intent(this, CourseDetailsActivity.class);

        // Receive the user's data from the Login activity
        userId = getIntent().getExtras().getInt("userId");
        userName = getIntent().getExtras().getString("userName");
        tvWelcome.setText("Welcome, " + userName);

        // Only one course can be selected in the list
        lvCourses.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        // One listener for all the category radio buttons
        CompoundButton.OnCheckedChangeListener radioListener = new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                onRadioButtonClicked(compoundButton);
            }
        };
        rdbAll.setOnCheckedChangeListener(radioListener);
        rdbProgramming.setOnCheckedChangeListener(radioListener);
        rdbWeb.setOnCheckedChangeListener(radioListener);
        rdbDesign.setOnCheckedChangeListener(radioListener);
        rdbAI.setOnCheckedChangeListener(radioListener);

        // CheckBox: show only the courses the user bought
        chkMyCourses.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                loadCourses();
            }
        });

        // Search button handler
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadCourses();
            }
        });

        // View Details button handler
        btnDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int position = lvCourses.getCheckedItemPosition();
                if (position == ListView.INVALID_POSITION) {
                    Toast.makeText(getApplicationContext(),
                            "Please select a course first", Toast.LENGTH_SHORT).show();
                } else {
                    intent.putExtra("userId", userId);
                    intent.putExtra("userName", userName);
                    intent.putExtra("courseId", courseIds.get(position));
                    startActivityForResult(intent, 0);
                }
            }
        });

        // Logout button handler: close this activity and go back to Login
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(getApplicationContext(),
                        "Logged out", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        loadCourses();
    }

    // Changes the category when a radio button is checked
    public void onRadioButtonClicked(View view) {
        boolean checked = ((RadioButton) view).isChecked();
        if (!checked) {
            return;     // ignore the radio button that became unchecked
        }
        int id = view.getId();
        if (id == R.id.rdbAll) {
            category = "%";
        } else if (id == R.id.rdbProgramming) {
            category = "Programming";
        } else if (id == R.id.rdbWeb) {
            category = "Web";
        } else if (id == R.id.rdbDesign) {
            category = "Design";
        } else if (id == R.id.rdbAI) {
            category = "AI";
        }
        loadCourses();
    }

    // Reads the courses from the database and shows them in the ListView
    public void loadCourses() {
        String search = edSearch.getText().toString().trim();
        Cursor cursor;
        if (chkMyCourses.isChecked()) {
            cursor = db.getMyCourses(userId, category, search);
        } else {
            cursor = db.getCourses(category, search);
        }

        ArrayList<String> titles = new ArrayList<String>();
        courseIds.clear();
        while (cursor.moveToNext()) {
            courseIds.add(cursor.getInt(0));
            String line = cursor.getString(1) + "  -  " + cursor.getInt(2) + " SAR";
            if (chkMyCourses.isChecked()) {
                line = line + "  (" + cursor.getString(3) + ")";
            }
            titles.add(line);
        }
        cursor.close();

        if (titles.size() == 0) {
            Toast.makeText(getApplicationContext(),
                    "No courses found", Toast.LENGTH_SHORT).show();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_single_choice, titles);
        lvCourses.setAdapter(adapter);
    }

    // Called when the user comes back from the Course Details activity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        loadCourses();     // refresh the list (the user may have bought or removed a course)
    }
}
