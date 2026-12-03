package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorController;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;

public class TurretTest extends OpMode{
    DcMotorEx turret, flywheel;


    public enum RunType{
        test,
        turretpidf,
        flywheelpidf
    }
    boolean yWasPressed = false;
    boolean outtake_running = false;

    double[] intervals = {10,1,.1,.01,.001};

    RunType curmode = RunType.test;
    double tps = 1300;

    boolean leftBumperWasPressed = false;
    boolean rightBumperWasPressed = false;

    @Override
    public void init() {
        turret = hardwareMap.get(DcMotorEx.class, "turret");
        flywheel = hardwareMap.get(DcMotorEx.class, "outtake");
        turret.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        turret.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public void init_loop() {
        telemetry.addLine("Turrettest");
    }

    @Override
    public void loop() {

        turret.setPower(gamepad1.left_stick_x/10);

        if (gamepad1.left_bumper && !leftBumperWasPressed) {
            tps -= 10;
        }
        leftBumperWasPressed = gamepad1.left_bumper;

        // Right bumper: increase speed by 50
        if (gamepad1.right_bumper && !rightBumperWasPressed) {
            tps += 10;
        }
        rightBumperWasPressed = gamepad1.right_bumper;

        if (gamepad1.y && !yWasPressed) {
            outtake_running = !outtake_running;
        }
        yWasPressed = gamepad1.y;




        if (outtake_running) {
            flywheel.setVelocity(tps);
        }else {
            flywheel.setVelocity(0);
        }
        telemetry.addLine("turret position: " + turret.getCurrentPosition());
        double actualVelocity = flywheel.getVelocity();
        telemetry.addData("Flywheel Actual", actualVelocity);
        telemetry.addData("Flywheel Target", outtake_running ? tps : 0);
        telemetry.addData("Error", outtake_running ? tps - actualVelocity : 0);
        updateTelemetry(telemetry);

    }
}
