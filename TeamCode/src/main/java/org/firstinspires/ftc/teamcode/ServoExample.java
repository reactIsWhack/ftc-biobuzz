package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.MotorControl.ServoPositional;

@TeleOp
public class ServoExample extends OpMode {
    private ServoPositional testServo = new ServoPositional();

    @Override
    public void init() {
        testServo.init(hardwareMap, "servo0");
    }

    @Override
    public void loop() {
        telemetry.addData("Servo position", testServo.getServoPosition());
        if (gamepad1.a) {
            testServo.setServoPositional(0);
        }

        if (!gamepad1.a){
            testServo.setServoPositional(1);
        }


    }
}
