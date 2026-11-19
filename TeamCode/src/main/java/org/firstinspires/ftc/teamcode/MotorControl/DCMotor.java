package org.firstinspires.ftc.teamcode.MotorControl;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Utils.ConstantsUtil;

public class DCMotor {

    private DcMotorEx myMotor;
    private double tpr;
    private double maxRPM;

    private double maxTPS;

    private double currentVelocity = 0;
    private double targetVelocity = 0;

    private double error = 0;
    private double kp;
    private boolean useP = true;

    private double currPercentSpeed;
    private int debounce = 0;
    private double dvTracker = 0;
    private double measuredVel = 0;

    public void init(HardwareMap hwMap, String motorName, boolean useP, double initPercent) {
        myMotor = hwMap.get(DcMotorEx.class, motorName);

        myMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        tpr = myMotor.getMotorType().getTicksPerRev();

        maxRPM = myMotor.getMotorType().getMaxRPM();

        maxTPS = maxRPM*tpr/60;
        this.kp = ConstantsUtil.getDCMotorKp();
        this.useP = useP;
        currPercentSpeed = initPercent;
    }

    public void changePercentSpeed(int change) {
        if (debounce > 0) return;

        final int maxDebounce = 30;
        currPercentSpeed = Math.max(Math.min(currPercentSpeed + change, 100), 0);
        debounce = maxDebounce;
    }

    public void setPercentSpeed(int newPercentSpeed) {
        currPercentSpeed = newPercentSpeed;
    }

    public void decrementDebounce() {
        debounce = Math.max(debounce-1, 0);
    }

    public void runMotor() {
        double currentSpeedRPM = maxRPM * (currPercentSpeed/100);
        double speedAsTPS = currentSpeedRPM * tpr / 60;

        if (useP) {
            targetVelocity = speedAsTPS;
            setVelocity(speedAsTPS);
        } else {
            myMotor.setVelocity(speedAsTPS);
        }
    }

    public void setVelocity(double targetSpeedAtTPS){
        error = targetSpeedAtTPS - myMotor.getVelocity();
        measuredVel = myMotor.getVelocity();
        double dv = kp * error;
        double newVelocity = myMotor.getVelocity() + dv;
        newVelocity = Math.max(Math.min(newVelocity, maxTPS), -maxTPS);
        myMotor.setVelocity(newVelocity);
        currentVelocity = newVelocity;
        dvTracker = dv;
    }
    public int getTickCnt() {
        return myMotor.getCurrentPosition();
    }

    public double getTpr() {
        return tpr;
    }

    public double getTargetVelocity() {
        return targetVelocity;
    }

    public double getError() {
        return error;
    }
    public double getCurrPercentSpeed() {
        return currPercentSpeed;
    }
    public double getTpsSpeed() {
        return currentVelocity;
    }
    public double getMaxTps() {
        return maxTPS;
    }
    public double getDv() {
        return dvTracker;
    }
    public double getMeasuredVel() {
        return measuredVel;
    }
}
