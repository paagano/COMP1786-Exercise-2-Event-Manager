
package com.example.eventmanager;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

/**
 * AddEventActivity allows the user to enter and validate event details.
 *
 * Features:
 * 1. Collects the five required event fields.
 * 2. Provides a calendar-based date picker.
 * 3. Validates required fields before saving.
 * 4. Requires an explicit selection of an event category.
 * 5. Returns the completed event details to MainActivity.
 *
 * User-facing text is stored in strings.xml for consistency.
 *
 * Exercise 2 uses temporary in-memory storage.
 * Persistent database storage will be introduced in Exercise 3.
 */
public class AddEventActivity extends AppCompatActivity {

    // ---------------------------------------------------------------
    // FORM CONTROLS
    // ---------------------------------------------------------------

    // Text fields used to enter event information.
    private EditText eventNameEditText;
    private EditText eventDateEditText;
    private EditText eventLocationEditText;
    private EditText eventOrganiserEditText;

    // Dropdown containing the permitted event categories.
    private Spinner eventTypeSpinner;

    // Displays validation messages when the input is invalid.
    private TextView formErrorTextView;

    // Buttons for saving the event or cancelling the operation.
    private Button saveEventButton;
    private Button cancelEventButton;

    // Holds the selected date in DD/MM/YYYY format.
    // Null indicates that no date has been selected.
    private String selectedDate = null;


    /**
     * Initialises the form and configures its event listeners.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Load the XML layout for the Add Event screen.
        setContentView(R.layout.activity_add_event);

        // Connect the Java variables to the XML views.
        initialiseViews();

        // Open the calendar when the date field is tapped.
        eventDateEditText.setOnClickListener(
                view -> showDatePicker()
        );

        // Validate the form and return the event when Save is tapped.
        saveEventButton.setOnClickListener(
                view -> validateAndSaveEvent()
        );

        // Close the form without adding an event.
        cancelEventButton.setOnClickListener(view -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }


    /**
     * Connects the form controls to their corresponding XML IDs.
     */
    private void initialiseViews() {

        eventNameEditText =
                findViewById(R.id.eventNameEditText);

        eventDateEditText =
                findViewById(R.id.eventDateEditText);

        eventLocationEditText =
                findViewById(R.id.eventLocationEditText);

        eventOrganiserEditText =
                findViewById(R.id.eventOrganiserEditText);

        eventTypeSpinner =
                findViewById(R.id.eventTypeSpinner);

        formErrorTextView =
                findViewById(R.id.formErrorTextView);

        saveEventButton =
                findViewById(R.id.saveEventButton);

        cancelEventButton =
                findViewById(R.id.cancelEventButton);
    }


    /**
     * Displays a date picker and stores the selected date.
     *
     * The date is formatted as DD/MM/YYYY using a format string
     * maintained in strings.xml.
     */
    private void showDatePicker() {

        // Use today's date as the initial calendar selection.
        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Create a dialog that lets the user select a date.
        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,
                        (datePicker, selectedYear,
                         selectedMonth, selectedDay) -> {

                            // Calendar months start at zero.
                            // Add one to obtain the displayed month.
                            int monthNumber = selectedMonth + 1;

                            // Format the selected date using the
                            // centralised date format resource.
                            selectedDate = String.format(
                                    Locale.UK,
                                    getString(R.string.date_format),
                                    selectedDay,
                                    monthNumber,
                                    selectedYear
                            );

                            // Display the selected date in the form.
                            eventDateEditText.setText(selectedDate);

                            // Remove any previous validation message.
                            hideValidationError();
                        },
                        year,
                        month,
                        day
                );

        // Show the calendar dialog.
        datePickerDialog.show();
    }


    /**
     * Validates all required fields before creating an event.
     *
     * Saving is stopped immediately when a required field is missing
     * or the event category has not been explicitly selected.
     */
    private void validateAndSaveEvent() {

        // Read text input and remove unnecessary surrounding spaces.
        String eventName =
                eventNameEditText.getText().toString().trim();

        String eventLocation =
                eventLocationEditText.getText().toString().trim();

        String eventOrganiser =
                eventOrganiserEditText.getText().toString().trim();


        // -----------------------------------------------------------
        // VALIDATE EVENT NAME
        // -----------------------------------------------------------

        if (eventName.isEmpty()) {
            showValidationError(R.string.error_event_name_required);
            eventNameEditText.requestFocus();
            return;
        }


        // -----------------------------------------------------------
        // VALIDATE EVENT DATE
        // -----------------------------------------------------------

        if (selectedDate == null || selectedDate.isEmpty()) {
            showValidationError(R.string.error_event_date_required);
            eventDateEditText.requestFocus();
            return;
        }


        // -----------------------------------------------------------
        // VALIDATE EVENT LOCATION
        // -----------------------------------------------------------

        if (eventLocation.isEmpty()) {
            showValidationError(R.string.error_event_location_required);
            eventLocationEditText.requestFocus();
            return;
        }


        // -----------------------------------------------------------
        // VALIDATE EVENT ORGANISER
        // -----------------------------------------------------------

        if (eventOrganiser.isEmpty()) {
            showValidationError(R.string.error_event_organiser_required);
            eventOrganiserEditText.requestFocus();
            return;
        }


        // -----------------------------------------------------------
        // VALIDATE EVENT TYPE SELECTION
        // -----------------------------------------------------------

        /*
         * Position zero contains the "Select event type" prompt.
         *
         * Requiring a position greater than zero ensures the user
         * deliberately selects one of the five valid categories.
         */
        if (eventTypeSpinner.getSelectedItemPosition() <= 0) {
            showValidationError(R.string.error_event_type_required);
            eventTypeSpinner.requestFocus();
            return;
        }

        // Retrieve the category selected by the user.
        Object selectedItem = eventTypeSpinner.getSelectedItem();

        // Protect against a missing dropdown selection.
        if (selectedItem == null) {
            showValidationError(R.string.error_event_type_required);
            eventTypeSpinner.requestFocus();
            return;
        }

        String eventType = selectedItem.toString();

        // Confirm that the selected category is permitted.
        if (!isValidEventType(eventType)) {
            showValidationError(R.string.error_event_type_invalid);
            eventTypeSpinner.requestFocus();
            return;
        }


        // -----------------------------------------------------------
        // CREATE THE EVENT
        // -----------------------------------------------------------

        // All five fields are valid, so create the Event model.
        Event event = new Event(
                eventName,
                selectedDate,
                eventLocation,
                eventOrganiser,
                eventType
        );


        // -----------------------------------------------------------
        // RETURN EVENT DETAILS TO MAINACTIVITY
        // -----------------------------------------------------------

        /*
         * Attach the event details to an Intent.
         * MainActivity receives these values through its
         * ActivityResultLauncher callback.
         */
        Intent resultIntent = new Intent();

        resultIntent.putExtra("event_name", event.getName());
        resultIntent.putExtra("event_date", event.getDate());
        resultIntent.putExtra("event_location", event.getLocation());
        resultIntent.putExtra("event_organiser", event.getOrganiser());
        resultIntent.putExtra("event_type", event.getType());

        // Indicate that the event was saved successfully.
        setResult(RESULT_OK, resultIntent);

        // Return to the dashboard.
        finish();
    }


    /**
     * Checks whether an event category is one of the five permitted
     * categories defined in strings.xml.
     *
     * @param eventType category selected by the user
     * @return true when the category is permitted; otherwise false
     */
    private boolean isValidEventType(String eventType) {

        return eventType.equals(getString(R.string.event_type_conference))
                || eventType.equals(getString(R.string.event_type_workshop))
                || eventType.equals(getString(R.string.event_type_seminar))
                || eventType.equals(getString(R.string.event_type_social))
                || eventType.equals(getString(R.string.event_type_other));
    }


    /**
     * Displays a validation message and makes it visible.
     *
     * @param messageResourceId string resource identifying the message
     */
    private void showValidationError(int messageResourceId) {

        formErrorTextView.setText(messageResourceId);
        formErrorTextView.setVisibility(View.VISIBLE);
    }


    /**
     * Hides the previous validation message.
     */
    private void hideValidationError() {

        formErrorTextView.setText("");
        formErrorTextView.setVisibility(View.GONE);
    }
}
