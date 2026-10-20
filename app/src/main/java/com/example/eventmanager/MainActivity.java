
package com.example.eventmanager;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

/**
 * MainActivity provides the main dashboard for the Event Manager app.
 *
 * Features:
 * 1. Displays the total number of events.
 * 2. Opens the Add Event form.
 * 3. Receives newly created events.
 * 4. Stores events temporarily in an ArrayList.
 * 5. Displays event cards containing all five required event details.
 * 6. Allows users to delete events after confirmation.
 * 7. Updates the event count and empty-state display automatically.
 *
 * User-facing text is maintained in strings.xml to encourage
 * consistent resource management and future localisation.
 *
 * Exercise 2 uses in-memory storage. Events are not permanently saved
 * after the application process terminates. Database persistence
 * will be introduced in Exercise 3.
 */
public class MainActivity extends AppCompatActivity {

    // ---------------------------------------------------------------
    // DASHBOARD VIEWS
    // ---------------------------------------------------------------

    // Displays the numerical count of events.
    private TextView totalEventsTextView;

    // Displays a message summarising the number of events.
    private TextView eventSummaryTextView;

    // Opens the screen for creating a new event.
    private Button addEventButton;

    // Displays an informative message when there are no events.
    private View emptyStateLayout;

    // Holds the dynamically generated event cards.
    private LinearLayout eventListLayout;


    // ---------------------------------------------------------------
    // TEMPORARY EVENT STORAGE
    // ---------------------------------------------------------------

    /**
     * Stores events created during the current application session.
     * Confirmed deletions remove the corresponding object from this list.
     */
    private final ArrayList<Event> events = new ArrayList<>();


    // ---------------------------------------------------------------
    // ADD EVENT RESULT HANDLER
    // ---------------------------------------------------------------

    /**
     * Receives the result returned by AddEventActivity.
     */
    private ActivityResultLauncher<Intent> addEventLauncher;


    /**
     * Initialises the dashboard and configures its controls.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge display.
        EdgeToEdge.enable(this);

        // Load the dashboard XML layout.
        setContentView(R.layout.activity_main);

        // Apply appropriate padding for the Android system bars.
        configureWindowInsets();

        // Connect Java variables to the views defined in XML.
        initialiseViews();

        // Register the callback that receives newly created events.
        registerAddEventResultHandler();

        // Configure the Add Event button.
        configureAddEventButton();

        // Display the initial dashboard state.
        refreshDashboard();
    }


    /**
     * Prevents dashboard content from being obscured by system bars.
     *
     * The root view in activity_main.xml must have the ID "main".
     */
    private void configureWindowInsets() {

        View rootView = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(
                rootView,
                (view, insets) -> {

                    // Obtain the inset sizes for the system bars.
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    // Apply the required padding to the root view.
                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );
    }


    /**
     * Connects dashboard variables to their corresponding XML views.
     */
    private void initialiseViews() {

        totalEventsTextView =
                findViewById(R.id.totalEventsTextView);

        eventSummaryTextView =
                findViewById(R.id.eventSummaryTextView);

        addEventButton =
                findViewById(R.id.addEventButton);

        emptyStateLayout =
                findViewById(R.id.emptyStateLayout);

        eventListLayout =
                findViewById(R.id.eventListLayout);
    }


    /**
     * Registers a callback for results returned by AddEventActivity.
     *
     * Only complete event details returned with RESULT_OK are added
     * to the dashboard.
     */
    private void registerAddEventResultHandler() {

        addEventLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    // Ignore cancelled forms or missing result data.
                    if (result.getResultCode() != RESULT_OK
                            || result.getData() == null) {
                        return;
                    }

                    Intent resultIntent = result.getData();

                    // Retrieve all five event fields from the result.
                    String name =
                            resultIntent.getStringExtra("event_name");

                    String date =
                            resultIntent.getStringExtra("event_date");

                    String location =
                            resultIntent.getStringExtra("event_location");

                    String organiser =
                            resultIntent.getStringExtra("event_organiser");

                    String type =
                            resultIntent.getStringExtra("event_type");

                    // Reject incomplete returned data.
                    if (name == null
                            || date == null
                            || location == null
                            || organiser == null
                            || type == null) {

                        Toast.makeText(
                                MainActivity.this,
                                R.string.error_event_details_unavailable,
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    // Construct an Event object from the returned values.
                    Event newEvent = new Event(
                            name,
                            date,
                            location,
                            organiser,
                            type
                    );

                    // Add the event to temporary in-memory storage.
                    events.add(newEvent);

                    // Refresh the event count and visible event cards.
                    refreshDashboard();

                    Toast.makeText(
                            MainActivity.this,
                            R.string.event_added_successfully,
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );
    }


    /**
     * Opens AddEventActivity when the Add Event button is tapped.
     */
    private void configureAddEventButton() {

        addEventButton.setOnClickListener(view -> {

            // Create an explicit Intent for the Add Event screen.
            Intent intent = new Intent(
                    MainActivity.this,
                    AddEventActivity.class
            );

            // Launch the form and wait for its result.
            addEventLauncher.launch(intent);
        });
    }


    // ---------------------------------------------------------------
    // DASHBOARD REFRESH
    // ---------------------------------------------------------------

    /**
     * Updates the summary and event list after a change.
     */
    private void refreshDashboard() {

        updateEventSummary(events.size());

        updateEventList();
    }


    /**
     * Updates the numerical event count and descriptive summary.
     *
     * @param eventCount current number of stored events
     */
    private void updateEventSummary(int eventCount) {

        // Display the numerical event count.
        totalEventsTextView.setText(String.valueOf(eventCount));

        // Display an appropriate summary for the current count.
        if (eventCount == 0) {

            eventSummaryTextView.setText(
                    R.string.event_count_zero
            );

        } else if (eventCount == 1) {

            eventSummaryTextView.setText(
                    R.string.event_count_one
            );

        } else {

            // Use a formatted string resource for plural counts.
            eventSummaryTextView.setText(
                    getString(
                            R.string.event_count_multiple,
                            eventCount
                    )
            );
        }
    }


    /**
     * Rebuilds the event list from the current ArrayList.
     *
     * The empty-state panel is displayed when no events remain.
     */
    private void updateEventList() {

        // Remove previously displayed cards before rebuilding the list.
        eventListLayout.removeAllViews();

        if (events.isEmpty()) {

            // Show the empty state when the collection is empty.
            emptyStateLayout.setVisibility(View.VISIBLE);
            eventListLayout.setVisibility(View.GONE);

            return;
        }

        // Hide the empty state when events are available.
        emptyStateLayout.setVisibility(View.GONE);
        eventListLayout.setVisibility(View.VISIBLE);

        // Generate a card for each event in the collection.
        for (Event event : events) {
            eventListLayout.addView(createEventCard(event));
        }
    }


    // ---------------------------------------------------------------
    // EVENT CARD CREATION
    // ---------------------------------------------------------------

    /**
     * Creates a card displaying one event and its Delete action.
     *
     * The Delete action is a compact, subtle text label aligned
     * to the bottom-right of the card.
     *
     * @param event event whose details should be displayed
     * @return completed event card
     */
    private View createEventCard(Event event) {

        // Create the main vertical container for the event card.
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);

        // Apply consistent internal spacing.
        int padding = dpToPixels(16);
        card.setPadding(padding, padding, padding, padding);

        // Give the card a white background and rounded corners.
        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dpToPixels(14));

        // Add a subtle border around the card.
        cardBackground.setStroke(
                dpToPixels(1),
                Color.rgb(225, 232, 240)
        );

        card.setBackground(cardBackground);

        // Leave space between neighbouring event cards.
        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dpToPixels(12);
        card.setLayoutParams(cardParams);


        // -----------------------------------------------------------
        // EVENT NAME
        // -----------------------------------------------------------

        TextView nameView = new TextView(this);
        nameView.setText(event.getName());
        nameView.setTextSize(18);
        nameView.setTextColor(Color.rgb(31, 41, 55));
        nameView.setTypeface(null, Typeface.BOLD);
        nameView.setMaxLines(3);

        card.addView(nameView);


        // -----------------------------------------------------------
        // EVENT TYPE
        // -----------------------------------------------------------

        TextView typeView = new TextView(this);

        typeView.setText(
                getString(R.string.event_card_type, event.getType())
        );

        typeView.setTextSize(13);
        typeView.setTextColor(Color.rgb(37, 99, 235));

        addCardDetail(card, typeView, 5);


        // -----------------------------------------------------------
        // EVENT DATE
        // -----------------------------------------------------------

        TextView dateView = new TextView(this);

        dateView.setText(
                getString(R.string.event_card_date, event.getDate())
        );

        dateView.setTextSize(14);
        dateView.setTextColor(Color.rgb(75, 85, 99));

        addCardDetail(card, dateView, 8);


        // -----------------------------------------------------------
        // EVENT LOCATION
        // -----------------------------------------------------------

        TextView locationView = new TextView(this);

        locationView.setText(
                getString(
                        R.string.event_card_location,
                        event.getLocation()
                )
        );

        locationView.setTextSize(14);
        locationView.setTextColor(Color.rgb(75, 85, 99));

        addCardDetail(card, locationView, 8);


        // -----------------------------------------------------------
        // EVENT ORGANISER
        // -----------------------------------------------------------

        TextView organiserView = new TextView(this);

        organiserView.setText(
                getString(
                        R.string.event_card_organiser,
                        event.getOrganiser()
                )
        );

        organiserView.setTextSize(14);
        organiserView.setTextColor(Color.rgb(75, 85, 99));

        addCardDetail(card, organiserView, 8);


        // -----------------------------------------------------------
        // SUBTLE DELETE ACTION — BOTTOM RIGHT
        // -----------------------------------------------------------

        /*
         * Create a full-width horizontal row.
         * END gravity positions the Delete label at the right edge.
         */
        LinearLayout deleteActionLayout = new LinearLayout(this);
        deleteActionLayout.setOrientation(LinearLayout.HORIZONTAL);
        deleteActionLayout.setGravity(
                Gravity.END | Gravity.CENTER_VERTICAL
        );

        LinearLayout.LayoutParams actionRowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        actionRowParams.topMargin = dpToPixels(6);
        deleteActionLayout.setLayoutParams(actionRowParams);


        /*
         * A TextView avoids the default Android Button's large minimum
         * dimensions and background styling.
         */
        TextView deleteAction = new TextView(this);

        deleteAction.setText(R.string.delete_event_action);
        deleteAction.setTextSize(12);
        deleteAction.setTextColor(Color.rgb(185, 55, 55));
        deleteAction.setGravity(Gravity.CENTER);

        // Make the label interactive and accessible.
        deleteAction.setClickable(true);
        deleteAction.setFocusable(true);

        deleteAction.setContentDescription(
                getString(
                        R.string.delete_event_content_description,
                        event.getName()
                )
        );

        /*
         * Provide a small touch target around the text without making
         * the label visually oversized.
         */
        deleteAction.setPadding(
                dpToPixels(12),
                dpToPixels(6),
                dpToPixels(4),
                dpToPixels(6)
        );

        // Apply the theme's selectable background for touch feedback.
        TypedValue selectableBackground = new TypedValue();

        if (getTheme().resolveAttribute(
                android.R.attr.selectableItemBackground,
                selectableBackground,
                true
        )) {
            deleteAction.setBackgroundResource(
                    selectableBackground.resourceId
            );
        }

        // Reuse the existing confirmation and deletion logic.
        deleteAction.setOnClickListener(
                view -> showDeleteConfirmation(event)
        );

        // Add the label to the right-aligned action row.
        deleteActionLayout.addView(deleteAction);

        // Place the action row at the bottom of the event card.
        card.addView(deleteActionLayout);

        return card;
    }


    /**
     * Adds an event detail with consistent spacing and text styling.
     *
     * @param card event card receiving the detail
     * @param detailView TextView containing the detail
     * @param topMarginDp spacing above the detail, in dp
     */
    private void addCardDetail(
            LinearLayout card,
            TextView detailView,
            int topMarginDp
    ) {

        // Allow detail text to wrap on narrow screens.
        detailView.setMaxLines(4);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dpToPixels(topMarginDp);
        detailView.setLayoutParams(params);

        card.addView(detailView);
    }


    // ---------------------------------------------------------------
    // DELETE CONFIRMATION
    // ---------------------------------------------------------------

    /**
     * Requests confirmation before removing an event.
     *
     * Cancelling leaves the event unchanged. Confirming removes the
     * selected event and refreshes the dashboard immediately.
     *
     * @param event event selected for deletion
     */
    private void showDeleteConfirmation(Event event) {

        new AlertDialog.Builder(this)

                .setTitle(R.string.delete_confirmation_title)

                .setMessage(
                        getString(
                                R.string.delete_confirmation_message,
                                event.getName()
                        )
                )

                // Remove the event only after explicit confirmation.
                .setPositiveButton(
                        R.string.delete_confirmation_action,
                        (dialog, which) -> {

                            boolean removed = events.remove(event);

                            if (removed) {

                                // Update the count, cards and empty state.
                                refreshDashboard();

                                Toast.makeText(
                                        MainActivity.this,
                                        R.string.event_deleted_successfully,
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                // Handle the unlikely case where the event
                                // is no longer present in the collection.
                                Toast.makeText(
                                        MainActivity.this,
                                        R.string.event_not_found,
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )

                // Leave the event unchanged if the user cancels.
                .setNegativeButton(
                        R.string.cancel_button,
                        (dialog, which) -> dialog.dismiss()
                )

                // Display the confirmation dialog.
                .show();
    }


    // ---------------------------------------------------------------
    // DISPLAY DIMENSION HELPER
    // ---------------------------------------------------------------

    /**
     * Converts density-independent pixels into physical pixels.
     *
     * This maintains consistent spacing across devices with
     * different screen densities.
     *
     * @param dp dimension in density-independent pixels
     * @return equivalent pixel dimension
     */
    private int dpToPixels(int dp) {

        return Math.round(
                dp * getResources().getDisplayMetrics().density
        );
    }
}
