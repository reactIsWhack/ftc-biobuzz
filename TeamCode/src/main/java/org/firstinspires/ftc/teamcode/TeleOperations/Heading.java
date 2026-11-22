package org.firstinspires.ftc.teamcode.TeleOperations;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.Turret;

@TeleOp
public class Heading extends OpMode {
    Turret turret = new Turret();
    private final double maxTurretAngle = 200;
    private final double tolerance = 0.15;

    @Override
    public void init() {
        turret.init(hardwareMap);
        turret.resetEncoder();
    }

    @Override
    public void loop() {
        turret.turnTurret(-30, telemetry);
        telemetry.update();
    }


    @Override
    public void stop() {
        turret.resetEncoder();
    }
}
