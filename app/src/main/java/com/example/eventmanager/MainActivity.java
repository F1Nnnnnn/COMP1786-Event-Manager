package com.example.eventmanager;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<Event> events = new ArrayList<>();

    private ArrayAdapter<Event> eventAdapter;
    private TextView txtEventCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Connect views
        Button btnAddEvent = findViewById(R.id.btnAddEvent);
        ListView listEvents = findViewById(R.id.listEvents);
        TextView txtEmpty = findViewById(R.id.txtEmpty);

        txtEventCount = findViewById(R.id.txtEventCount);

        // Set up the event list
        eventAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                events
        );

        listEvents.setAdapter(eventAdapter);
        listEvents.setEmptyView(txtEmpty);

        btnAddEvent.setOnClickListener(v -> showAddEventDialog());

        updateEventCount();
    }

    private void showAddEventDialog() {

        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_add_event, null);

        EditText edtName = dialogView.findViewById(
                R.id.edtEventName);

        EditText edtDate = dialogView.findViewById(
                R.id.edtEventDate);

        EditText edtLocation = dialogView.findViewById(
                R.id.edtEventLocation);

        EditText edtOrganiser = dialogView.findViewById(
                R.id.edtEventOrganiser);

        Spinner spType = dialogView.findViewById(
                R.id.spEventType);

        // Available event types
        String[] eventTypes = {
                "Conference",
                "Workshop",
                "Seminar",
                "Social",
                "Other"
        };

        ArrayAdapter<String> typeAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        eventTypes
                );

        typeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spType.setAdapter(typeAdapter);

        edtDate.setOnClickListener(v -> showDatePicker(edtDate));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add New Event")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Event", null)
                .create();

        dialog.show();

        // Validate input before saving
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String name = edtName.getText()
                            .toString().trim();

                    String date = edtDate.getText()
                            .toString().trim();

                    String location = edtLocation.getText()
                            .toString().trim();

                    String organiser = edtOrganiser.getText()
                            .toString().trim();

                    String type = spType.getSelectedItem()
                            .toString();

                    if (name.isEmpty()) {
                        edtName.setError("Please enter event name");
                        edtName.requestFocus();
                        return;
                    }

                    if (date.isEmpty()) {
                        edtDate.setError("Please select event date");

                        Toast.makeText(this,
                                "Please select event date",
                                Toast.LENGTH_SHORT).show();

                        return;
                    }

                    if (location.isEmpty()) {
                        edtLocation.setError("Please enter location");
                        edtLocation.requestFocus();
                        return;
                    }

                    if (organiser.isEmpty()) {
                        edtOrganiser.setError("Please enter organiser");
                        edtOrganiser.requestFocus();
                        return;
                    }

                    // Create a new event
                    Event event = new Event(
                            name,
                            date,
                            location,
                            organiser,
                            type
                    );

                    // Add event to the list
                    events.add(event);
                    eventAdapter.notifyDataSetChanged();

                    updateEventCount();

                    Toast.makeText(this,
                            "Event added successfully",
                            Toast.LENGTH_SHORT).show();

                    dialog.dismiss();
                });
    }

    private void showDatePicker(EditText edtDate) {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    String date = String.format(
                            Locale.US,
                            "%02d/%02d/%04d",
                            selectedDay,
                            selectedMonth + 1,
                            selectedYear
                    );

                    edtDate.setText(date);
                    edtDate.setError(null);
                },
                year,
                month,
                day
        );

        datePicker.show();
    }

    private void updateEventCount() {
        txtEventCount.setText(
                "All Events (" + events.size() + ")"
        );
    }
}
