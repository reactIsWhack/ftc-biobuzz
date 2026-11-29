package org.firstinspires.ftc.teamcode.TeleOperations;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.pedropathing.control.PIDFController;
import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.localization.PoseTracker;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.Hardware.DCMotor;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;
import com.qualcomm.robotcore.hardware.Servo;//Servo
/*
* NOTES
* Rohan wants intake to be left trigger
* I think this means reverse intake should be right bumper.
* */

@TeleOp(name = "CombinedTeleop", group = "TeleOp")
public class CombinedTeleOp extends OpMode {
    Drivetrain drivetrain = new Drivetrain();
//    private Turret turret = new Turret();
    private Follower follower;
    private final DCMotor shootingMotor = new DCMotor();
    private final DCMotor headingMotor = new DCMotor();
    private Servo transferStopper;
    private final Intake intake = new Intake();
    private final double intakeSpeedRegular = 5;

    private double range = 45;
    private double shootingMotorWarmUpSec = 1;
    private final double kpShootingMotor = 4;
    private ElapsedTime runtime = new ElapsedTime();
    private double defaultShootingSpeed = 55;
    private boolean prevHoldingA = false;
    private double lateral;
    private double turn;
    private double targetHeading = 0;
    private double turningDeadzone = 0.05;
    private final PIDFController headingPID = new PIDFController(new PIDFCoefficients(1,0,0,0));
    private Pose start = new Pose(9.6194, 117.7556, Math.toRadians(90));
    private Pose lockPose = null;

    @Override
    public void init() {
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(start);
        //drivetrain.init(hardwareMap, telemetry);
        shootingMotor.init(hardwareMap, "shootingMotor", true, defaultShootingSpeed, kpShootingMotor);
        headingMotor.init(hardwareMap, "headingMotor", true, 30, kpShootingMotor);
        transferStopper = hardwareMap.get(Servo.class, "transferStopper");
        intake.init(hardwareMap, intakeSpeedRegular);
//        turret.init(hardwareMap);
    }

    @Override
    public void start(){
        follower.startTeleopDrive();
        targetHeading = follower.getPose().getHeading();
    }

    public void shoot() {
        shootingMotor.setPercentSpeed(shootingMotor.getCurrPercentSpeed());
        shootingMotor.runMotor(shootingMotor.getTprNormal());
    }

    @Override
    public void loop() {
        //Read stick inputs
        double forward = -gamepad1.left_stick_y*65; // [-65, 65]
        double lateral = -gamepad1.left_stick_x*65; // [-65, 65]
        double turnInput = -gamepad1.right_stick_x*40; // [-40, 40]

        if(gamepad1.dpad_right){
            targetHeading = follower.getPose().getHeading();
        }

        double turnOutput;
        if(Math.abs(turnInput) > turningDeadzone){
            turnOutput=turnInput;
            targetHeading = follower.getPose().getHeading();
        } else{
            double error = normalizeAngle(targetHeading - follower.getPose().getHeading());
            headingPID.updateError(error);
            turnOutput = headingPID.run();
        }
        // move drivetrain
        follower.setTeleOpDrive(forward, lateral, turnOutput, true);
        follower.update(); // update robot's pose

        //drivetrain.drive((-gamepad1.left_stick_y)*0.65, (-gamepad1.left_stick_x)*0.65, (gamepad1.right_stick_x)*0.4);
        shootingMotor.decrementDebounce();
//      Attemoted trigger usage for intake
//        if(gamepad1.left_trigger > 0.05){
//            intake.runIntake();
//        }else{
//            intake.runIntake(-gamepad1.right_trigger);
//        }

        // SHOOTING MOTOR SPEED CONTROL - gamepad 1
        // right bumper increments speed, left bumper decrements speed
        if (gamepad2.right_bumper) {
            shootingMotor.changePercentSpeed(1);
        } else if (gamepad2.left_bumper) {
            shootingMotor.changePercentSpeed(-1);
        };

        // RUNNING INTAKE - gamepad 1
        // if right trigger pressed more than 0.05, intake pollen
        // if right trigger pressed less tha 0.05, run intake backwards (release pollen)
        if (gamepad1.right_bumper) intake.runIntake(intakeSpeedRegular);
        else if (gamepad1.left_bumper) intake.runIntake(-intakeSpeedRegular);

        // RUNNING INTAKE - gamepad 2
        // if b is pressed, run intake backwards
        if (gamepad2.b) intake.runIntake(-intakeSpeedRegular);

        // if a is pressed, wait 1 second before the intake starts running - shooting motor starts running
        if (gamepad2.a) {
            if (!prevHoldingA) runtime.reset();

            if (runtime.seconds() >= shootingMotorWarmUpSec) {

                intake.runIntake(intakeSpeedRegular);
                transferStopper.setPosition(0.7);

            }
            shoot();
        }

        prevHoldingA = gamepad2.a;

        // SHOOTING - gamepad 2
        // press y to shoot
        if (gamepad2.y) shoot();
//        if(gamepad1.dpad_left){
//            transferStopper.setPosition(0.5); // Let-balls-through position
//        }else{
//            transferStopper.setPosition(1); // Stopping-balls position
//        }

        //
        if (!gamepad1.a && !gamepad1.y && !gamepad1.b && !gamepad2.a && !gamepad2.y && !gamepad2.b && !gamepad1.left_bumper && !gamepad1.right_bumper) {
            shootingMotor.stopMotor();
            intake.stopIntake();
            transferStopper.setPosition(1); // Stopping-balls position
        }




//
//        double desiredAngle = 0;
//        if (gamepad2.left_trigger > 0.05) {
//            desiredAngle = gamepad2.left_trigger * range;
//        } else if (gamepad2.right_trigger > 0.05) {
//            desiredAngle = -1 * gamepad2.right_trigger * range;
//        }
//        turret.turnTurret(desiredAngle, telemetry);

//        if (gamepad2.left_trigger > 0.05) {
//            headingMotor.setPower(gamepad2.left_trigger*0.1);
//        } else if (gamepad2.right_trigger > 0.05) {
//            headingMotor.setPower(-gamepad2.right_trigger*0.1);
//        }

        telemetry.addData("max speed (tps)", shootingMotor.getMaxTps());
        telemetry.addData("current speed (tps)", shootingMotor.getTpsSpeed());
        telemetry.addData("error", shootingMotor.getError());
        telemetry.addData("curr percent", shootingMotor.getCurrPercentSpeed());
        telemetry.update();
    }
    private double normalizeAngle(double angle){
        while (angle > Math.PI) angle -= 2 * Math.PI;
        while (angle < -Math.PI) angle += 2 * Math.PI;
        return angle; // [-pi, pi]
    }
}
