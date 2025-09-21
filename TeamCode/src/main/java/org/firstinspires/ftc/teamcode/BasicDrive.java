/* Copyright (c) 2021 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;

import Components.AprilTagCamera;
import Components.DriveTrain;

@TeleOp(name="Basic Drive", group="Linear OpMode")
//@Disabled
public class BasicDrive extends LinearOpMode {

    // Wheel Motors
    private DcMotor fr_motor = null;
    private DcMotor fl_motor = null;
    private DcMotor br_motor = null;
    private DcMotor bl_motor = null;

    // components
    private DriveTrain drive_train = null;
    private AprilTagCamera aprilTagCamera = null;

    @Override
    public void runOpMode() {
        // get motors from hardwaremap
        fr_motor = hardwareMap.get(DcMotor.class, "fr");
        fl_motor = hardwareMap.get(DcMotor.class, "fl");
        br_motor = hardwareMap.get(DcMotor.class, "br");
        bl_motor = hardwareMap.get(DcMotor.class, "bl");

        // create components
        drive_train = new DriveTrain(fr_motor, fl_motor, br_motor, bl_motor);
        aprilTagCamera = new AprilTagCamera();

        // init
        drive_train.init();
        aprilTagCamera.init(hardwareMap.get(WebcamName.class, "")); // TODO: add webcam name

        // wait for match to start (driver presses PLAY)
        waitForStart();

        // game loop (repeats until match is over)
        while (opModeIsActive()) {

            // Only do april tag stuff when A is pressed on Player 1
            double turn = gamepad1.right_stick_x;
            // Reset the PID at start of tracking
            if (gamepad1.aWasPressed()){
                aprilTagCamera.resetPID();
            }
            if (gamepad1.a) {
                // Check for april tags
                aprilTagCamera.getDetections();

                // print detected april tag ids
                int[] april_tag_ids = aprilTagCamera.getCurrentAprilTagIDCodes();
                for (int aprilTagId : april_tag_ids) {
                    telemetry.addData("TagID", aprilTagId);
                }
                if (april_tag_ids.length == 0) {
                    telemetry.addData("No tags detected", null);
                }

                // get movement data from april tags
                turn = aprilTagCamera.getTurretMovement()[0];
            }

            // driving
            drive_train.updateDriveTrain(
                    // translational movement
                    gamepad1.left_stick_x, gamepad1.left_stick_y,
                    // turning
                    turn
            );
            telemetry.update();
        }
    }
}
