package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Drives backward, runs the launcher + feeder, turns left or right, then backs up.
 * SETUP: Change the values in the "ROBOT SETTINGS" section to match your robot,
 * and make sure the motor names match your Robot Configuration on the Driver Hub.
 */
@Autonomous(name = "auto_left", group = "Starter")
public class auto_left extends LinearOpMode {

    // ===== ROBOT SETTINGS (edit these) =====
    private static final String LEFT_MOTOR_NAME  = "left_drive";
    private static final String RIGHT_MOTOR_NAME = "right_drive";

    // Outtake motor + feeder servo names (must match your Robot Configuration)
    private static final String OUTTAKE_MOTOR_NAME = "launcher";
    private static final String FEEDER_SERVO_NAME  = "windmill";

    // Outtake speed
    private static final int OUTTAKE_RPM = 3500;
    // Encoder ticks per rev of the OUTTAKE motor (28 = goBILDA 6000 RPM Yellow Jacket 1:1)
    private static final double OUTTAKE_TICKS_PER_REV = 28;
    private static final double OUTTAKE_TICKS_PER_SEC = OUTTAKE_RPM * OUTTAKE_TICKS_PER_REV / 60.0;

    // How long the feeder runs (milliseconds) while the robot is stopped
    private static final int FEED_TIME_MS = 4000;

    // Encoder ticks per one full motor shaft rotation (check your motor's spec sheet)
    // Examples: goBILDA 312 RPM = 537.7, REV HD Hex 40:1 = 1120, TETRIX = 1440
    private static final double TICKS_PER_MOTOR_REV = 537.7;

    // Gear ratio between motor and wheel (1.0 if the wheel is directly on the motor shaft)
    private static final double GEAR_RATIO = 1.0;

    // Wheel diameter in inches (4 in = 100 mm is common; measure yours)
    private static final double WHEEL_DIAMETER_INCHES = 3.77953;

    private static final double DRIVE_POWER = 0.4;
    private static final double TURN_POWER = 0.3;

    // Which way to turn after shooting: false = left, true = right
    private static final boolean TURN_RIGHT = false;

    // All distances are positive numbers. The code below handles direction.
    // Inches to back up before shooting
    private static final double FIRST_BACKUP_INCHES = 15.0;

    private static final double TURN_INCHES = 11.0;
    // Inches to back up after the turn
    private static final double SECOND_TURN_INCHES = -11.0;
    private static final double SECOND_BACKUP_INCHES = 36.0;
    private static final double THIRD_BACKUP_INCHES = 84.0;

    private static final double FOURTH_BACKUP_INCHES = 14.0;




    // =======================================

    private static final double TICKS_PER_INCH =
            (TICKS_PER_MOTOR_REV * GEAR_RATIO) / (WHEEL_DIAMETER_INCHES * Math.PI);

    private DcMotor leftMotor;
    private DcMotor rightMotor;
    private DcMotorEx outtakeMotor;
    private CRServo feederServo;

    @Override
    public void runOpMode() {
        leftMotor  = hardwareMap.get(DcMotor.class, LEFT_MOTOR_NAME);
        rightMotor = hardwareMap.get(DcMotor.class, RIGHT_MOTOR_NAME);

        outtakeMotor = hardwareMap.get(DcMotorEx.class, OUTTAKE_MOTOR_NAME);
        feederServo  = hardwareMap.get(CRServo.class, FEEDER_SERVO_NAME);
        outtakeMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // If they spin the wrong way, flip these:
        // outtakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        // feederServo.setDirection(DcMotorSimple.Direction.REVERSE);

        // One side is mirrored, so reverse one motor.
        // If the first move goes FORWARD instead of backward, swap FORWARD and REVERSE here.
        leftMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        rightMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        telemetry.addData("Status", "Ready - press PLAY");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            // Start spinning the outtake up to 2500 RPM right away
            outtakeMotor.setVelocity(OUTTAKE_TICKS_PER_SEC);
            driveBackward(FIRST_BACKUP_INCHES, DRIVE_POWER);
            feederServo.setPower(1.0);
            double startTime = getRuntime();
            while (opModeIsActive() && (getRuntime() - startTime) * 1000 < FEED_TIME_MS) {
                double currentRpm = outtakeMotor.getVelocity() * 60.0 / OUTTAKE_TICKS_PER_REV;
                telemetry.addData("Outtake RPM", "%.0f", currentRpm);
                telemetry.update();
            }
            feederServo.setPower(0);
            outtakeMotor.setVelocity(0);
            turn(TURN_INCHES, TURN_POWER);
            driveBackward(SECOND_BACKUP_INCHES, DRIVE_POWER);
            turn(SECOND_TURN_INCHES, DRIVE_POWER);
            driveBackward(THIRD_BACKUP_INCHES, DRIVE_POWER);
            turn(TURN_INCHES, TURN_POWER);
            driveBackward(FOURTH_BACKUP_INCHES, DRIVE_POWER);


        }

        // Make sure everything is off at the end
        outtakeMotor.setVelocity(0);
        feederServo.setPower(0);

        telemetry.addData("Status", "Done");
        telemetry.update();
    }

    /**
     * Drives backward by the given number of inches.
     */
    private void driveBackward(double inches, double power) {
        int ticks = (int) Math.round(inches * TICKS_PER_INCH);
        runToPositions(-ticks, -ticks, power);
    }

    /**
     * Turns in place, in the direction set by TURN_RIGHT. The wheels move
     * opposite ways by the same distance. "inches" is how far each wheel travels.
     */
    private void turn(double inches, double power) {
        int ticks = (int) Math.round(inches * TICKS_PER_INCH);
        if (TURN_RIGHT) {
            runToPositions(ticks, -ticks, power);
        } else {
            runToPositions(-ticks, ticks, power);
        }
    }

    /**
     * Moves each side to its own target (in ticks) and waits until both arrive.
     */
    private void runToPositions(int leftTicks, int rightTicks, double power) {
        leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        leftMotor.setTargetPosition(leftTicks);
        rightMotor.setTargetPosition(rightTicks);

        leftMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        // In RUN_TO_POSITION mode, power is magnitude only; direction comes from the target.
        leftMotor.setPower(Math.abs(power));
        rightMotor.setPower(Math.abs(power));

        while (opModeIsActive() && (leftMotor.isBusy() || rightMotor.isBusy())) {
            telemetry.addData("Left target / now", "%d / %d", leftTicks, leftMotor.getCurrentPosition());
            telemetry.addData("Right target / now", "%d / %d", rightTicks, rightMotor.getCurrentPosition());
            telemetry.update();
        }

        leftMotor.setPower(0);
        rightMotor.setPower(0);

        leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
}