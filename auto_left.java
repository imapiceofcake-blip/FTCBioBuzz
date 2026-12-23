package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/**
 * Drives backward, runs the launcher + feeder, turns left or right, then backs up.
 * The route is set here; motor names, directions and tuning are in Robot.java.
 */
@Autonomous(name = "auto_left", group = "Starter")
public class auto_left extends LinearOpMode {

    // ===== ROUTE SETTINGS (edit these) =====
    // How many times to feed, how long each feed runs, and the pause after each one
    private static final int FEED_COUNT = 4;
    private static final int FEED_TIME_MS = 4000;
    private static final int FEED_PAUSE_MS = 1000;


    // Windmill rotations before each feed, and the pause after them.
    // The windmill is a continuous servo with no position feedback, so rotations are timed:
    // adjust WINDMILL_MS_PER_ROTATION until it makes exactly one full turn in that time.
    private static final int WINDMILL_ROTATIONS = 2;
    private static final int WINDMILL_MS_PER_ROTATION = 750;
    private static final int WINDMILL_PAUSE_MS = 750;

    // Which way to turn after shooting: false = left, true = right
    private static final boolean TURN_RIGHT = false;

    // Backup distances are positive numbers. A negative turn goes the opposite way.
    // Inches to back up before shooting
    private static final double FIRST_BACKUP_INCHES = 15.0;

    private static final double TURN_INCHES = 12.0;
    // Inches to back up after the turn
    private static final double SECOND_TURN_INCHES = -12.0;
    private static final double SECOND_BACKUP_INCHES = 40.0;
    private static final double THIRD_BACKUP_INCHES = 84.0;

    private static final double FOURTH_BACKUP_INCHES = 16.0;
    // =======================================



    @Override
    public void runOpMode() {
        Robot robot = new Robot(this);
        robot.initDrive();
        robot.initLauncher();
        robot.initIntake();
        robot.resetDriveEncoders();

        telemetry.addData("Status", "Ready - press PLAY");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            // Start spinning up the launcher right away
            robot.setLauncherRpm(Robot.AUTO_LAUNCHER_RPM);
            robot.driveInches(-FIRST_BACKUP_INCHES, Robot.AUTO_DRIVE_POWER);


                robot.feedForMs(FEED_TIME_MS);
                //set intake power
                robot.setIntakePower(1.0);
                for (int i = 0 ; i < 5; i++) {
                    robot.windmill.setPower(1);
                    sleep(1500);
                    robot.windmill.setPower(0);
                    sleep(750);
                }

            robot.intake.setPower(0.0);
            robot.rightIntakeServo.setPower(0);
            robot.leftIntakeServo.setPower(0);
            robot.setLauncherRpm(0);

            robot.turnInches(TURN_INCHES, TURN_RIGHT, Robot.AUTO_TURN_POWER);
            robot.driveInches(-SECOND_BACKUP_INCHES, Robot.AUTO_DRIVE_POWER);
            robot.turnInches(SECOND_TURN_INCHES, TURN_RIGHT, Robot.AUTO_DRIVE_POWER);
            robot.driveInches(-THIRD_BACKUP_INCHES, Robot.AUTO_DRIVE_POWER);
            robot.turnInches(TURN_INCHES, TURN_RIGHT, Robot.AUTO_TURN_POWER);
            robot.driveInches(-FOURTH_BACKUP_INCHES, Robot.AUTO_DRIVE_POWER);
        }

        // Make sure everything is off at the end
        robot.setLauncherRpm(0);
        robot.setFeeding(false);

        telemetry.addData("Status", "Done");
        telemetry.update();
    }
}
