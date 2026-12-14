package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

/**
 * Flywheel PIDF tuner for a 6000 RPM, 1:1 motor (28 ticks/rev).
 *
 * Controls (gamepad1):
 *   Y          - toggle between high and low target velocity
 *   Dpad Up    - P up        Dpad Down  - P down
 *   Dpad Right - F up        Dpad Left  - F down
 *   B          - cycle P step size
 *   A          - cycle F step size
 *   X (hold)   - run intake + transfer
 */
@TeleOp(name = "Flywheel Tuner", group = "Tuning")
public class FlywheelTuner extends OpMode {

    // ---- Motor constants (6000 RPM, 1:1) ----
    static final double TICKS_PER_REV = 28.0;
    static final double MAX_RPM = 6000.0;
    static final double MAX_TICKS_PER_SEC = MAX_RPM / 60.0 * TICKS_PER_REV; // 2800
    static final double F_ESTIMATE = 32767.0 / MAX_TICKS_PER_SEC;           // ~11.70

    // ---- Targets (ticks/sec) ----
    // Low is set well below high so the Y toggle gives a clear step response.
    // Change lowVelocity back to 1360 if you want two nearby shooting speeds.
    public double highVelocity = 1380;
    public double lowVelocity = 900;
    public double curTargetVelocity = highVelocity;

    // ---- PIDF ----
    double P = 170;
    double F = 11.743;

    double[] stepSizes = {10.0, 1.0, 0.1, 0.01, 0.001};
    int pStepIndex = 1;
    int fStepIndex = 3;

    public DcMotorEx flywheel;
    public DcMotor intake;
    CRServo transfer;

    @Override
    public void init() {
        flywheel = hardwareMap.get(DcMotorEx.class, "outtake");
        flywheel.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        applyPIDF();

        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        transfer = hardwareMap.get(CRServo.class, "transfer");

        telemetry.addLine("Init complete");
        telemetry.addData("Max ticks/sec", "%.0f", MAX_TICKS_PER_SEC);
        telemetry.addData("Estimated F", "%.3f", F_ESTIMATE);
        telemetry.update();
    }

    @Override
    public void loop() {
        // Toggle target velocity
        if (gamepad1.yWasPressed()) {
            curTargetVelocity = (curTargetVelocity == highVelocity) ? lowVelocity : highVelocity;
        }

        // Cycle step sizes
        if (gamepad1.bWasPressed()) {
            pStepIndex = (pStepIndex + 1) % stepSizes.length;
        }
        if (gamepad1.aWasPressed()) {
            fStepIndex = (fStepIndex + 1) % stepSizes.length;
        }

        // Adjust gains (only push to the hub when something changed)
        boolean pidfChanged = false;

        if (gamepad1.dpadLeftWasPressed()) {
            F = round3(Math.max(0, F - stepSizes[fStepIndex]));
            pidfChanged = true;
        }
        if (gamepad1.dpadRightWasPressed()) {
            F = round3(F + stepSizes[fStepIndex]);
            pidfChanged = true;
        }
        if (gamepad1.dpadUpWasPressed()) {
            P = round3(P + stepSizes[pStepIndex]);
            pidfChanged = true;
        }
        if (gamepad1.dpadDownWasPressed()) {
            P = round3(Math.max(0, P - stepSizes[pStepIndex]));
            pidfChanged = true;
        }

        if (pidfChanged) {
            applyPIDF();
        }
        if (gamepad1.leftBumperWasPressed()){
            curTargetVelocity-=20;
        }
        if(gamepad1.rightBumperWasPressed()){
            curTargetVelocity+=20;
        }

        // Intake / transfer
        if (gamepad1.x) {
            intake.setPower(-1);
            transfer.setPower(1); // same physical direction as the old REVERSE + (-1)
        } else {
            intake.setPower(0);
            transfer.setPower(0);
        }

        // Flywheel velocity (clamped to what the motor can actually do)
        double safeTarget = Math.min(curTargetVelocity, MAX_TICKS_PER_SEC);
        flywheel.setVelocity(safeTarget);

        double curVelocity = flywheel.getVelocity();
        double error = safeTarget - curVelocity;

        telemetry.addData("Target Velocity", "%.1f", safeTarget);
        telemetry.addData("Current Velocity", "%.2f", curVelocity);
        telemetry.addData("Error", "%.2f", error);
        telemetry.addData("Current RPM", "%.0f", curVelocity / TICKS_PER_REV * 60.0);
        telemetry.addLine("-----------------------------");
        telemetry.addData("P", "%.3f", P);
        telemetry.addData("F", "%.3f (est. %.3f)", F, F_ESTIMATE);
        telemetry.addData("P step (B)", "%.3f", stepSizes[pStepIndex]);
        telemetry.addData("F step (A)", "%.3f", stepSizes[fStepIndex]);
        telemetry.update();
    }

    @Override
    public void stop() {
        flywheel.setVelocity(0) ;
        intake.setPower(0);
        transfer.setPower(0);
    }

    private void applyPIDF() {
        flywheel.setPIDFCoefficients(
                DcMotorEx.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(P, 0, 0, F));
    }

    private double round3(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}