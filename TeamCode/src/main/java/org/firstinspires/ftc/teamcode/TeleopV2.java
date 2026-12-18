package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name = "TeleOpV2 Logan")
public class TeleopV2 extends OpMode {

    // Drive motors
    private DcMotor rfDrive, lfDrive, rbdrive, lbdrive, transfer;

    private DcMotorEx turret,flywheel;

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

    private boolean xwaspressed = false;

    private double tps = 1400;

    @Override
    public void init() {
        initHardware();
        telemetry.addLine("TeleOp initialized");
        telemetry.update();
        Scheduler.reset();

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

        transfer = hardwareMap.get(DcMotor.class, "transfer");
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);


        turret = hardwareMap.get(DcMotorEx.class, "turret");
        flywheel = hardwareMap.get(DcMotorEx.class, "outtake");
        turret.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        turret.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turret.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);;
    }

    @Override
    public void loop() {
        manageDriving();
        manageTransfer();
        manageOuttake();
        manageEmergencyStop();
        manageTelemetry();

        Scheduler.execute();
        updateTelemetry(telemetry);


    }

    private void manageOuttake() {
        turret.setPower(gamepad2.left_stick_x/2);


        if (gamepad1.left_bumper && !leftBumperWasPressed) {
            tps -= 50;
        }
        leftBumperWasPressed = gamepad1.left_bumper;

        // Right bumper: increase speed by 50
        if (gamepad1.right_bumper && !rightBumperWasPressed) {
            tps += 50;
        }
        rightBumperWasPressed = gamepad1.right_bumper;

        if (gamepad1.y && !yWasPressed) {
            schedule(shoot((int) tps));
        }





        telemetry.addLine("turret position: " + turret.getCurrentPosition());
        double actualVelocity = flywheel.getVelocity();
        telemetry.addData("Flywheel Actual", actualVelocity);
        telemetry.addData("Flywheel Target", outtake_running ? tps : 0);
        telemetry.addData("Error", outtake_running ? tps - actualVelocity : 0);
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


    private void manageTransfer(){
        if(gamepad1.x){
            xwaspressed = !xwaspressed;
        }
        if (xwaspressed) {
            transfer.setPower(1);
        } else {
            transfer.setPower(0);
        }
    }



    public Command shoot(int tpm){
        return
                sequential(
                        repeat(sequential(
                                runOuttakeWheel(tpm),
                                runTransfer(tpm)
                        ),3),
                        runOuttakeWheel(0));

    }

    public Command runOuttakeWheel(int speed){
        return Command.build()
                .setStart(()->
                        flywheel.setVelocity(speed)
                )
                .setDone(()->Math.abs(flywheel.getVelocity()-speed) < 20)
                .requiring(flywheel);
    }


    public Command runTransfer(int tpm){
        ElapsedTime elapsedTime = new ElapsedTime();
        return
                Command.build()
                        .setStart(()->{ transfer.setPower(1);})
                        .setDone(()->Math.abs(flywheel.getVelocity()-tpm)<20)
                        .setEnd((endCondition)->transfer.setPower(0))
                        .requiring(transfer,flywheel);

    }
}