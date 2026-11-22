package org.firstinspires.ftc.teamcode.Auton;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;

@Autonomous
public class BasicAuton extends OpMode {
    Drivetrain drivetrain = new Drivetrain();

    ElapsedTime timer = new ElapsedTime();
    Turret turret = new Turret();
    private final double slowDownTime = 0.2;
    private final double fwdTime = 1;
    @Override
    public void init() {
        drivetrain.init(hardwareMap, telemetry);
        turret.init(hardwareMap);
        timer.reset();


    }

    @Override
    public void loop() {

        if(timer.seconds() > 1 && timer.seconds() <= fwdTime+1){
            drivetrain.drive(-0.8,0,0);
        } else if (timer.seconds() > fwdTime+1 && timer.seconds() <= fwdTime+1+slowDownTime) {
            drivetrain.drive(0.6, 0, 0);
        } else if (timer.seconds() > fwdTime+1+slowDownTime) {
            drivetrain.drive(0, 0, 0);
        }
    }
}
