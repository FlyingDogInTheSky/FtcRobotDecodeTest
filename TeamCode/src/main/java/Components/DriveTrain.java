package Components;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

public class DriveTrain {
    private DcMotor fr_motor = null;
    private DcMotor fl_motor = null;
    private DcMotor br_motor = null;
    private DcMotor bl_motor = null;
    public DriveTrain(DcMotor fr_motor, DcMotor fl_motor, DcMotor br_motor, DcMotor bl_motor){
        this.fr_motor = fr_motor;
        this.fl_motor = fl_motor;
        this.br_motor = br_motor;
        this.bl_motor = bl_motor;
    }

    public void init(){
        fr_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        fl_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        br_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        bl_motor.setDirection(DcMotorSimple.Direction.FORWARD);

        fr_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fl_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        br_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bl_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void updateDriveTrain(double left_x_heading, double left_y_heading, double turing){
        // gets the direction and magnatude of each joystick
        double drive_direction = Math.atan2(left_y_heading, left_x_heading);
        double drive_speed = Math.sqrt( (left_x_heading * left_x_heading) + (left_y_heading * left_y_heading) );

        // adds a dead zone so robot doesn't wander on idle
        if(drive_speed < 0.1) {
            drive_speed = 0;
        }

        double fr_power = Math.sin(drive_direction - Math.PI / 4) * drive_speed;
        double bl_power = fr_power;
        double fl_power = Math.sin(drive_direction + Math.PI / 4) * drive_speed;
        double br_power = fl_power;

        fr_power += turing;
        br_power += turing;
        fl_power -= turing;
        bl_power -= turing;

        // make sure no values are over 1
        double max_power_attempted = Math.max(Math.max(
                Math.abs(fr_power),
                Math.abs(br_power)
        ),Math.max(
                Math.abs(fl_power),
                Math.abs(bl_power)
        ));

        if( max_power_attempted > 1 ){
            fr_power /= max_power_attempted;
            br_power /= max_power_attempted;
            fl_power /= max_power_attempted;
            bl_power /= max_power_attempted;
        }

        fr_motor.setPower(fr_power);
        fl_motor.setPower(fl_power);
        br_motor.setPower(br_power);
        bl_motor.setPower(bl_power);
    }
}
