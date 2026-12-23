package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/**
 * Drives backward, turns, then backs up again without shooting.
 * The route is set here; motor names, directions and tuning are in Robot.java.
 */
@Autonomous(name = "auto_left_noshoot", group = "Starter")
public class auto_left_noshoot extends LinearOpMode {

    // ===== ROUTE SETTINGS (edit these) =====
    // Which way a positive turn goes: false = left, true = right
    private static final boolean TURN_RIGHT = false;

    // Backup distances are positive numbers. A negative turn goes the opposite way.
    private static final double FIRST_BACKUP_INCHES = 24.0;
    private static final double TURN_INCHES = -12.0;
    private static final double SECOND_BACKUP_INCHES = 18.0;
    // =======================================

    @Override
    public void runOpMode() {
        Robot robot = new Robot(this);
        robot.initDrive();
        robot.resetDriveEncoders();

        telemetry.addData("Status", "Ready - press PLAY");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            robot.driveInches(-FIRST_BACKUP_INCHES, Robot.AUTO_DRIVE_POWER);
            robot.turnInches(TURN_INCHES, TURN_RIGHT, Robot.AUTO_DRIVE_POWER);
            robot.driveInches(-SECOND_BACKUP_INCHES, Robot.AUTO_DRIVE_POWER);
        }
    }
}
