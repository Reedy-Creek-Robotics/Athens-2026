package org.firstinspires.ftc.teamcode;


import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name = "outtake IVy")
public class outtakeTest extends OpMode {
    DcMotorEx flywheel;
    DcMotor intake;
    CRServo transfer;
    @Override
    public void init() {
        flywheel = hardwareMap.get(DcMotorEx.class, "outtake");
        flywheel.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        transfer = hardwareMap.get(CRServo.class, "transfer");
        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(92, 0, 0, 11.643));
        Scheduler.reset();

    }

    @Override
    public void loop() {
        if(gamepad1.squareWasPressed()){
            Scheduler.schedule(shoot(1240));
        }
        Scheduler.execute();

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
                        .setStart(()->{ transfer.setPower(1);
                        intake.setPower(1);
                        })
                        .setDone(()->Math.abs(flywheel.getVelocity()-tpm)<20)
                        .setEnd((endCondition)->transfer.setPower(0))
                        .requiring(transfer,flywheel);

    }




}
