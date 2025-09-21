package Components;

import android.graphics.Canvas;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.opencv.core.Mat;

import java.util.ArrayList;
import java.util.List;

public class AprilTagCamera {
    // offset of camera to turret TODO: tune these for the location of the turret
    private static double x_offset = 0;
    private static double y_offset = 0;
    private static double z_offset = 0;
    // Blue goal: 20, Red Goal: 24, Obelisk: 21, 22, 23
    private static int target_apriltag_id = 20;
    AprilTagProcessor aprilTagProcessor = null; // I think its in charge of april tag computation
    VisionPortal visionPortal = null; // I think its in charge of the actual camera
    List<AprilTagDetection> aprilTagDetections = null;
    PIDF base_pidf = null;
    public AprilTagCamera(){}

    public void init(WebcamName webcamName){
        // use the builder for finer control over settings
        aprilTagProcessor = AprilTagProcessor.easyCreateWithDefaults();
        visionPortal = VisionPortal.easyCreateWithDefaults(webcamName, aprilTagProcessor);
        base_pidf = new PIDF(0.001, 0, 0, 0); // TODO: Tune the parameters here to smooth the movement of the turret base
    }
    public void getDetections(){
        aprilTagDetections = aprilTagProcessor.getDetections();
    }

    public int[] getCurrentAprilTagIDCodes(){
        if (aprilTagDetections == null){
            return new int[0];
        }
        int[] id = new int[aprilTagDetections.size()];
        for(int i = 0; i < id.length; i++){
            id[i] = aprilTagDetections.get(i).id;
        }
        return id;
    }

    public void resetPID(){
        base_pidf.reset();
    }

    // Returns base rotation and vertical rotation of a shooting turret at specified offset
    // TODO: Add up/down movement
    public double[] getTurretMovement(){
        if (aprilTagDetections == null){
            return new double[]{0, 0};
        }
        double[] movements = new double[2];
        for(int i = 0; i < aprilTagDetections.size(); i++){
            AprilTagDetection aprilTagDetection = aprilTagDetections.get(i);
            if (aprilTagDetection.id == target_apriltag_id){
                // get vector from turret to tag
                double turret_vec_x = aprilTagDetection.ftcPose.x + x_offset;
                double turret_vec_y = aprilTagDetection.ftcPose.y + y_offset;
                double turret_vec_z = aprilTagDetection.ftcPose.z + z_offset;
                // TODO: Account for current turret angle
                double bearing = Math.atan2(turret_vec_x, turret_vec_y);
                // TODO: Change the PID inputs when it is actually a turret
                double smoothed_base_speed = Math.min(1, Math.max(-1, base_pidf.smooth(bearing, 0)));
                return new double[]{smoothed_base_speed, 0};
            }
        }
        return movements;
    }
}
