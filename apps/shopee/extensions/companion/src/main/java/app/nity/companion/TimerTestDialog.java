package app.nity.companion;

import android.app.AlertDialog;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/** An isolated local preview; never reads reward state or invokes a claim action. */
final class TimerTestDialog {
    private static final long DURATION_MS = 30_000L;
    private final AlertDialog dialog;
    private final TextView remaining;
    private final TextView status;
    private final Button start;
    private CountDownTimer timer;

    TimerTestDialog(RewardsActivity activity) {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(activity.dp(24), activity.dp(12), activity.dp(24), activity.dp(16));
        remaining = activity.text("00:30", 40, RewardsActivity.TEXT, true);
        remaining.setContentDescription("30 seconds remaining");
        body.addView(remaining);
        status = activity.text("Ready · local test only", 14, RewardsActivity.MUTED, false);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        body.addView(status);
        activity.space(body, 12);
        body.addView(activity.text("No reward requests or coin records. Leaving this screen cancels the test.", 13, RewardsActivity.MUTED, false));
        start = activity.button("Start 30-second test", this::start, true);
        activity.space(body, 16);
        body.addView(start);
        activity.addButton(body, "Reset", this::reset, false);
        dialog = new AlertDialog.Builder(activity)
                .setTitle("30-second timer test")
                .setView(body)
                .setNegativeButton("Close", (d, which) -> dismiss())
                .create();
        dialog.setOnDismissListener(d -> cancel());
    }

    void show() { dialog.show(); }

    void dismiss() { cancel(); dialog.dismiss(); }

    private void cancel() {
        if (timer != null) { timer.cancel(); timer = null; }
    }

    private void reset() {
        cancel();
        display(DURATION_MS);
        status.setText("Ready · local test only");
        start.setEnabled(true);
    }

    private void display(long milliseconds) {
        long seconds = (milliseconds + 999L) / 1000L;
        remaining.setText(String.format(Locale.US, "%02d:%02d", seconds / 60L, seconds % 60L));
        remaining.setContentDescription(seconds + " seconds remaining");
    }

    private void start() {
        cancel();
        display(DURATION_MS);
        start.setEnabled(false);
        status.setText("Running · local test only");
        timer = new CountDownTimer(DURATION_MS, 250L) {
            @Override public void onTick(long milliseconds) { display(milliseconds); }
            @Override public void onFinish() {
                timer = null;
                display(0L);
                status.setText("Test complete · no reward requested");
                start.setEnabled(true);
            }
        }.start();
    }
}
