package org.firstinspires.ftc.teamcode;

import static java.lang.Math.abs;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp(name = "Red Turret Tracking Test")
public class RedTurretTrackingTest extends OpMode {
    Turret turret;
    DcMotorEx flywheel;

    private AprilTagProcessor aprilTag;

    private VisionPortal visionPortal;
    AprilTagClusterDetection targetCluster;

    double tps = 1300;

    boolean outtake_running = false;
    private boolean leftBumperWasPressed=false;
    private boolean rightBumperWasPressed=false;
    private boolean yWasPressed=false;


    @Override
    public void init() {
        turret = new Turret(hardwareMap);
        flywheel = hardwareMap.get(DcMotorEx.class, "outtake");
        initAprilTag();
    }

    @Override
    public void loop() {
        turret.update();
        turret.moveDegrees(anglechange());


        telemetry.addData("turret position", turret.current_position);
        telemetry.addData("turret target", targetCluster.metadata.shortName);
        telemetry.addData("target distance (across ground)",targetCluster.ftcPose.range);
        telemetry.addData("target distance (lense-goal 3d)", targetCluster.ftcPose.elevation);


        telemetry.addData("turret velocity", tps);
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


    }


    private void initAprilTag() {

        // Create the AprilTag processor.
        aprilTag = new AprilTagProcessor.Builder()

                // The following default settings are available to un-comment and edit as needed.
                .setDrawAxes(true)  // changed in V12.0
                //.setDrawCubeProjection(false)
                //.setDrawTagOutline(true)
                //.setTagFamily(AprilTagProcessor.TagFamily.TAG_36h11)
                //.setTagLibrary(AprilTagGameDatabase.getCenterStageTagLibrary())
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)


                // == CAMERA CALIBRATION ==
                // If you do not manually specify calibration parameters, the SDK will attempt
                // to load a predefined calibration for your camera.
                //.setLensIntrinsics(578.272, 578.272, 402.145, 221.506)
                // ... these parameters are fx, fy, cx, cy.

                .build();

        // Adjust Image Decimation to trade-off detection-range for detection-rate.
        // eg: Some typical detection data using a Logitech C920 WebCam
        // Decimation = 1 ..  Detect 2" Tag from 10 feet away at 10 Frames per second
        // Decimation = 2 ..  Detect 2" Tag from 6  feet away at 22 Frames per second
        // Decimation = 3 ..  Detect 2" Tag from 4  feet away at 30 Frames Per Second (default)
        // Decimation = 3 ..  Detect 5" Tag from 10 feet away at 30 Frames Per Second (default)
        // Note: Decimation can be changed on-the-fly to adapt during a match.
        aprilTag.setDecimation(2);

        // Create the vision portal by using a builder.
        VisionPortal.Builder builder = new VisionPortal.Builder();

        // Set the camera (webcam vs. built-in RC phone camera).

        builder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));


        // Choose a camera resolution. Not all cameras support all resolutions.
        //builder.setCameraResolution(new Size(640, 480));

        // Enable the RC preview (LiveView).  Set "false" to omit camera monitoring.
        //builder.enableLiveView(true);

        // Set the stream format; MJPEG uses less bandwidth than default YUY2.
        //builder.setStreamFormat(VisionPortal.StreamFormat.YUY2);

        // Choose whether or not LiveView stops if no processors are enabled.
        // If set "true", monitor shows solid orange screen if no processors enabled.
        // If set "false", monitor shows camera view without annotations.
        //builder.setAutoStopLiveView(false);

        // Set and enable the processor.
        builder.addProcessor(aprilTag);

        // Build the Vision Portal, using the above settings.
        visionPortal = builder.build();

        // Disable or re-enable the aprilTag processor at any time.
        //visionPortal.setProcessorEnabled(aprilTag, true);

    }


    @SuppressLint("DefaultLocale")
    private double anglechange(){
        List<AprilTagDetection> currentDetections = aprilTag.getDetections();
        telemetry.addData("# AprilTags Detected", currentDetections.size());

        // Step through the list of detections and display info for each one.
        for (AprilTagDetection detection : currentDetections) {
            if (detection instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection clusterDet = (AprilTagClusterDetection) detection;
                    if(clusterDet.metadata.name.startsWith("R")&&abs(clusterDet.ftcPose.roll)<90){
                        targetCluster = (AprilTagClusterDetection) detection;
                    }

            }
        }
        return targetCluster.ftcPose.bearing;
    }
}
