package org.firstinspires.ftc.teamcode.TeleOperations;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;

@TeleOp
public class DrivetrainOp extends OpMode {
    private Drivetrain drivetrain = new Drivetrain();
    @Override
    public void init() {
        drivetrain.init(hardwareMap, telemetry);
    }

    @Override
    public void loop() {
        drivetrain.drive(gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
    }
}
