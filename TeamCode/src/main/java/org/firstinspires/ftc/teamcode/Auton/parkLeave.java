package org.firstinspires.ftc.teamcode.Auton;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Hardware.DCMotor;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous(name = "parkLeave", group = "Autonomous")
public class parkLeave extends LinearOpMode {

    private Follower follower;
    private final double kpShootingMotor = 3;

    private Turret turret = new Turret();
    private DCMotor shootingMotor;

    private final Pose startPoint = new Pose(0, 0, Math.toRadians(270));
    private final Pose parkPoint = new Pose (-5, 13, Math.toRadians(270));

    private PathChain path1Chain;
    private int pathState;


    public void buildPaths() {
        path1Chain = follower.pathBuilder()
                .addPath(new BezierLine(startPoint, parkPoint))
                .setLinearHeadingInterpolation(startPoint.getHeading(), parkPoint.getHeading())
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
                if (!follower.isBusy()) {
                    pathState = -1;
                }
                break;
        }
    }

    @Override
    public void runOpMode() throws InterruptedException {

        follower = Constants.createFollower(hardwareMap);
        pathState = 0;

        shootingMotor = new DCMotor();
        shootingMotor.init(hardwareMap, "shootingMotor", true, 58, 3);
        buildPaths();

        follower.setStartingPose(startPoint);
        follower.update();
        waitForStart();

        if (isStopRequested()) return;
        pathState = 0;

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
