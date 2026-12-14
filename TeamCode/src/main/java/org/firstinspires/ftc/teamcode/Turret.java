package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Turret {
    // ticks on motor per degree of movement on the turret
    final double TicksPerDegree = 59147.0 / 14400.0;

    DcMotorEx turret;

    double current_position;

    public final  double init_position;



    public Turret(HardwareMap hardwareMap){
        turret = hardwareMap.get(DcMotorEx.class, "turret");
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setTargetPosition(0);
        turret.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        init_position = turret.getCurrentPosition();
        current_position = turret.getCurrentPosition()/TicksPerDegree;//in degrees (we dont like radians)

    }

    /**
     * used to move the turret x degreess right from the curretn position.
     *
     * if the turret is at 10 degrees and you pass 10 degrees, it will move it to 20 degrees
     * @param degrees
     */
    public void moveDegrees(double degrees){
        double finaltarget = degrees+current_position;
        turret.setMotorEnable();
        if(degrees+current_position<-180){
            finaltarget+=360;
        }else if(degrees+current_position>180){
            finaltarget-=360;
        }
        turret.setTargetPosition((int) Degrees2Ticks(finaltarget));
        turret.setMotorEnable();
        turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);

    }


    /**
     * moves the turret to the position passed, no matter where it is.
     * if the turret is at 10 degrees, and you pass 10 degrees, it will still be at 10 degrees
     * *note it is bot relative
     * @param degrees
     */
    public void RunToAngle(double degrees){
        turret.setMotorEnable();
        turret.setTargetPosition((int) Degrees2Ticks(degrees));
    }


    public void EStop(){
        turret.setMotorDisable();
    }


    /**
     * converts angles for the turret to ticks.
     * @param degrees
     * @return  the ticks for the motor
     */
    private double Degrees2Ticks(double degrees){
        return TicksPerDegree*degrees;
    }


    /**
     * updates the current position of the turret in degrees. This should be called in a loop to keep the position updated.
     */
    public void update(){
        current_position = turret.getCurrentPosition()/TicksPerDegree;
        turret.setPower(.7);
    }
}
