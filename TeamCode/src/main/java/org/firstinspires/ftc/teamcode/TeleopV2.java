package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp(name = "TeleOpV2 Logan")
public class TeleopV2 extends OpMode {

    // Drive motors
    private DcMotor rfDrive, lfDrive, rbdrive, lbdrive;

    private int intakeMode = 0;
    private int transferMode = 0;
    private boolean outtake_running = false;

    // Previous button states
    private boolean dpadDownWasPressed = false;
    private boolean dpadUpWasPressed = false;
    private boolean dpadLeftWasPressed = false;
    private boolean dpadRightWasPressed = false;
    private boolean yWasPressed = false;
    private boolean leftBumperWasPressed = false;
    private boolean rightBumperWasPressed = false;

    @Override
    public void init() {
        initHardware();
        telemetry.addLine("TeleOp initialized");
        telemetry.update();

    }

    private void initHardware() {
        rfDrive = hardwareMap.get(DcMotor.class, "rfdrive");
        lfDrive = hardwareMap.get(DcMotor.class, "lfdrive");
        rbdrive = hardwareMap.get(DcMotor.class, "rbdrive");
        lbdrive = hardwareMap.get(DcMotor.class, "lbdrive");

        lfDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        lbdrive.setDirection(DcMotorSimple.Direction.REVERSE);
        rfDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        rbdrive.setDirection(DcMotorSimple.Direction.FORWARD);



        lfDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rfDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        lbdrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rbdrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

    }

    @Override
    public void loop() {
        manageDriving();
        manageEmergencyStop();
        manageTelemetry();
    }

    private void manageDriving() {
        double forward = -gamepad1.left_stick_y;
        double right = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;

        double frontLeftPower = forward + right + rotate;
        double frontRightPower = forward - right - rotate;
        double backLeftPower = forward - right + rotate;
        double backRightPower = forward + right - rotate;

        double maxPower = Math.max(1.0,
                Math.max(
                        Math.max(Math.abs(frontLeftPower),
                                Math.abs(frontRightPower)),
                        Math.max(Math.abs(backLeftPower),
                                Math.abs(backRightPower))
                ));

        lfDrive.setPower(frontLeftPower / maxPower);
        rfDrive.setPower(frontRightPower / maxPower);
        lbdrive.setPower(backLeftPower / maxPower);
        rbdrive.setPower(backRightPower / maxPower);
    }




    private void manageEmergencyStop() {
        // X: stop drivetrain and all mechanisms
        if (gamepad1.x) {
            intakeMode = 0;
            transferMode = 0;
            outtake_running = false;

            lfDrive.setPower(0);
            rfDrive.setPower(0);
            lbdrive.setPower(0);
            rbdrive.setPower(0);

        }
    }

    private void manageTelemetry() {
        telemetry.addData("Working", true);
        telemetry.addData("Intake Mode", intakeMode);
        telemetry.addData("Transfer Mode", transferMode);
        telemetry.addData("Flywheel Running", outtake_running);
        telemetry.addData("Reverse Flywheel", gamepad1.b);
        telemetry.update();
    }

    @Override
    public void stop() {
        lfDrive.setPower(0);
        rfDrive.setPower(0);
        lbdrive.setPower(0);
        rbdrive.setPower(0);

    }
}