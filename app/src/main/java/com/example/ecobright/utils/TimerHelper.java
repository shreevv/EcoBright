package com.example.ecobright.utils;

import android.os.CountDownTimer;

/*
 * TimerHelper handles reusable countdown timer logic.
 *
 * It keeps timer code clean and separate from Activity code.
 *
 * Used in:
 * - FocusSessionActivity
 * - Future break timer feature
 */
public class TimerHelper {

    private CountDownTimer countDownTimerInstance;

    private long totalTimerDurationInMilliseconds;
    private long remainingTimerDurationInMilliseconds;

    private boolean timerRunningStatus = false;

    private TimerCallback timerCallbackInterface;

    /*
     * Callback interface sends timer updates back to the Activity.
     */
    public interface TimerCallback {

        void onTimerTick(long remainingMilliseconds);

        void onTimerFinished();
    }

    /*
     * Constructor receives total timer duration and callback.
     */
    public TimerHelper(long totalDurationInMilliseconds, TimerCallback callback) {
        this.totalTimerDurationInMilliseconds = totalDurationInMilliseconds;
        this.remainingTimerDurationInMilliseconds = totalDurationInMilliseconds;
        this.timerCallbackInterface = callback;
    }

    /*
     * Starts countdown timer.
     */
    public void startTimer() {

        if (timerRunningStatus) {
            return;
        }

        countDownTimerInstance = new CountDownTimer(remainingTimerDurationInMilliseconds, 1000) {

            @Override
            public void onTick(long millisecondsUntilFinished) {

                remainingTimerDurationInMilliseconds = millisecondsUntilFinished;

                if (timerCallbackInterface != null) {
                    timerCallbackInterface.onTimerTick(remainingTimerDurationInMilliseconds);
                }
            }

            @Override
            public void onFinish() {

                timerRunningStatus = false;
                remainingTimerDurationInMilliseconds = 0;

                if (timerCallbackInterface != null) {
                    timerCallbackInterface.onTimerFinished();
                }
            }
        };

        countDownTimerInstance.start();
        timerRunningStatus = true;
    }

    /*
     * Pauses timer by cancelling CountDownTimer
     * while preserving remaining time.
     */
    public void pauseTimer() {

        if (countDownTimerInstance != null) {
            countDownTimerInstance.cancel();
        }

        timerRunningStatus = false;
    }

    /*
     * Stops and resets timer to original duration.
     */
    public void stopAndResetTimer() {

        if (countDownTimerInstance != null) {
            countDownTimerInstance.cancel();
        }

        remainingTimerDurationInMilliseconds = totalTimerDurationInMilliseconds;
        timerRunningStatus = false;
    }

    /*
     * Fully cancels timer, usually used inside onDestroy().
     */
    public void releaseTimer() {

        if (countDownTimerInstance != null) {
            countDownTimerInstance.cancel();
            countDownTimerInstance = null;
        }

        timerRunningStatus = false;
    }

    /*
     * Returns timer running status.
     */
    public boolean isTimerRunning() {
        return timerRunningStatus;
    }

    /*
     * Returns remaining milliseconds.
     */
    public long getRemainingTimerDurationInMilliseconds() {
        return remainingTimerDurationInMilliseconds;
    }

    /*
     * Returns total milliseconds.
     */
    public long getTotalTimerDurationInMilliseconds() {
        return totalTimerDurationInMilliseconds;
    }

    /*
     * Allows Activity to change duration if needed.
     */
    public void setTotalTimerDurationInMilliseconds(long totalDurationInMilliseconds) {
        this.totalTimerDurationInMilliseconds = totalDurationInMilliseconds;
        this.remainingTimerDurationInMilliseconds = totalDurationInMilliseconds;
    }

    /*
     * Converts milliseconds to mm:ss format.
     * Format string should come from strings.xml when displaying in Activity.
     */
    public int getRemainingMinutes() {
        return (int) (remainingTimerDurationInMilliseconds / 60000);
    }

    public int getRemainingSeconds() {
        return (int) ((remainingTimerDurationInMilliseconds / 1000) % 60);
    }
}