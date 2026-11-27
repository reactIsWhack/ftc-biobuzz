package org.firstinspires.ftc.teamcode.Hardware;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class ServoPositional {

    private Servo servoPositional;

    public void init(HardwareMap hwMap, String servoName) {
        servoPositional = hwMap.get(com.qualcomm.robotcore.hardware.Servo.class, servoName);
        servoPositional.scaleRange(0.4, 0.5);
    }

    public void setServoPositional(double angle) {
        servoPositional.setPosition(angle); // angle --> [0, 1] where 1 in this case is 180
    }

    public double getServoPosition(){
        return servoPositional.getPosition()*180;
    }
}
