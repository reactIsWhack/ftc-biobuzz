package org.firstinspires.ftc.teamcode.Auton;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Hardware.DCMotor;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;

@Autonomous(name = "ShootAuto", group = "Autonomous")
public class ShootAuto extends LinearOpMode {

    private Follower follower;
    private final double kpShootingMotor = 3;

    private Turret turret = new Turret();
    private DCMotor shootingMotor;

    private final Pose shootAuto = new Pose(57.7042, 8.0188, Math.toRadians(270));
    private final Pose shootPoint = new Pose (58, 24, Math.toRadians(270));
    private final Pose parkPoint = new Pose (13, 94, Math.toRadians(-90));
    private final Pose parkPointControl = new Pose (20, 40);

    private PathChain path1Chain;
    private PathChain path2Chain;
    private Timer pathTimer = new Timer();
    private int pathState;


    public void shoot() {
        shootingMotor.setPercentSpeed(shootingMotor.getCurrPercentSpeed());
        shootingMotor.runMotor(shootingMotor.getTprNormal());
    }

    public void buildPaths() {
        path1Chain = follower.pathBuilder()
                .addPath(new BezierLine(shootAuto, shootPoint))
                .setLinearHeadingInterpolation(shootAuto.getHeading(), shootPoint.getHeading())
                .build();
        path2Chain = follower.pathBuilder()
                .addPath(new BezierCurve(shootPoint, parkPointControl, parkPoint))
                .setTangentHeadingInterpolation()
                .setReversed()
                .build();
    }

    public void autonomousPathUpdate() {
        switch (pathState) {
            case 0:
                follower.followPath(path1Chain);
                if (!follower.isBusy()) {
                    pathState = 1;
                }
            case 1:
                shoot();

                if(pathTimer.getElapsedTime() > 7){
                    shootingMotor.setPercentSpeed(0);
                }
                pathState = 2;
                break;
            case 2:
                follower.followPath(path2Chain);
                if (!follower.isBusy()) {
                    pathState = 3;
                }
                break;
            case 3:
                if (!follower.isBusy()) {
                    pathState = -1;
                }
                break;
        }
    }

    public void setPathState(int newState){
        pathState = newState;
        pathTimer.resetTimer();
    }

    @Override
    public void runOpMode() throws InterruptedException {

        follower = Constants.createFollower(hardwareMap);
        pathState = 0;

        shootingMotor = new DCMotor();
        shootingMotor.init(hardwareMap, "shootingMotor", true, 58, 3);
        buildPaths();

        follower.setStartingPose(shootAuto);
        follower.update();
        waitForStart();

        if (isStopRequested()) return;
        setPathState(0);

        while (opModeIsActive()) {
            follower.update();
            autonomousPathUpdate();

            telemetry.addData("x: ", follower.getPose().getX());
            telemetry.addData("y: ", follower.getPose().getY());
            telemetry.addData("heading: ", follower.getPose().getHeading());
            telemetry.addData("path state: ", pathState);
            telemetry.update();

            if (follower.getCurrentPath() != null) {
                telemetry.addData("Path t-value: ", follower.getCurrentTValue());
                telemetry.addData("Path number: ", follower.getCurrentPathNumber());
            }

            telemetry.update();
        }
    }
}
