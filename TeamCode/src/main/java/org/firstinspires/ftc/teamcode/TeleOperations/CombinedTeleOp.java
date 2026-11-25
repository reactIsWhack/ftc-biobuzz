package org.firstinspires.ftc.teamcode.TeleOperations;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Hardware.DCMotor;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;

@TeleOp
public class CombinedTeleOp extends OpMode {
    Drivetrain drivetrain = new Drivetrain();
    private Turret turret = new Turret();
    private final DCMotor shootingMotor = new DCMotor();
    private final Intake intake = new Intake();
    private final double intakeSpeedRegular = 5;
    private final double intakeSpeedSlow = 1;
    private final double intakeSpeedFast = 30;

    private double range = 45;
    private double shootingMotorWarmUpSec = 1;
    private ElapsedTime runtime = new ElapsedTime();
    private double defaultShootingSpeed = 55;
    private boolean prevHoldingA = false;

    @Override
    public void init() {
        drivetrain.init(hardwareMap, telemetry);
        shootingMotor.init(hardwareMap, "shootingMotor", true, defaultShootingSpeed);
        intake.init(hardwareMap, intakeSpeedRegular);
        turret.init(hardwareMap);
    }

    public void shoot() {
        shootingMotor.setPercentSpeed(shootingMotor.getCurrPercentSpeed());
        shootingMotor.runMotor(shootingMotor.getTprNormal());
    }

    @Override
    public void loop() {
        drivetrain.drive(gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x);
        shootingMotor.decrementDebounce();
        if (gamepad1.right_bumper) {
            shootingMotor.changePercentSpeed(1);
        } else if (gamepad1.left_bumper) {
            shootingMotor.changePercentSpeed(-1);
        };

        if (gamepad1.a) intake.runIntake(intakeSpeedRegular);
        if (gamepad1.b) intake.runIntake(-intakeSpeedRegular);

        if (gamepad2.y) shoot();

        if (gamepad2.a) {
            // if not previously holding b, run shooting motor for 1 second, then start intake
            if (!prevHoldingA) runtime.reset();

            if (runtime.seconds() >= shootingMotorWarmUpSec) intake.runIntake(intakeSpeedRegular);
            shoot();
        }
        if (gamepad2.b) intake.runIntake(-intakeSpeedRegular);
        prevHoldingA = gamepad2.a;

        if (!gamepad1.a && !gamepad1.y && !gamepad1.b && !gamepad2.a && !gamepad2.y && !gamepad2.b) {
            shootingMotor.stopMotor();
            intake.stopIntake();
        }

        double desiredAngle = 0;
        if (gamepad2.left_trigger > 0) {
            desiredAngle = gamepad2.left_trigger * range;
        } else if (gamepad2.right_trigger > 0) {
            desiredAngle = -1 * gamepad2.right_trigger * range;
        }
        turret.turnTurret(desiredAngle, telemetry);

        telemetry.addData("max speed (tps)", shootingMotor.getMaxTps());
        telemetry.addData("current speed (tps)", shootingMotor.getTpsSpeed());
        telemetry.addData("error", shootingMotor.getError());
        telemetry.addData("curr percent", shootingMotor.getCurrPercentSpeed());
        telemetry.update();
    }
}
