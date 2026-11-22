package org.firstinspires.ftc.teamcode.Hardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Utils.ConstantsUtil;

public class DCMotor {

    private DcMotorEx myMotor;
    final private double tprTurn = 145.1;
    private double tprNormal;
    private double maxRPM;

    private double maxTps;

    private double currentVelocity = 0;

    private double error = 0;
    private double kp;
    private boolean useP = true;

    private double currPercentSpeed;
    private int debounce = 0;
    private double measuredVel = 0;

    public void init(HardwareMap hwMap, String motorName, boolean useP, double initPercent) {
        myMotor = hwMap.get(DcMotorEx.class, motorName);
        myMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


        tprNormal = myMotor.getMotorType().getTicksPerRev();
        maxRPM = myMotor.getMotorType().getMaxRPM();

        maxTps = maxRPM*tprNormal/60;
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

    public void setPercentSpeed(double newPercentSpeed) {
        currPercentSpeed = newPercentSpeed;
    }

    public void decrementDebounce() {
        debounce = Math.max(debounce-1, 0);
    }

    public void runMotor(double tpr) {
        double currentSpeedRPM = maxRPM * (currPercentSpeed/100);
        double speedAsTPS = currentSpeedRPM * tpr / 60;

        if (useP) {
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
        newVelocity = Math.max(Math.min(newVelocity, maxTps), -maxTps);
        myMotor.setVelocity(newVelocity);
        currentVelocity = newVelocity;
    }
    public void reverseDirection() {
        myMotor.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void stopMotor() {
        setVelocity(0);
    }

    public void setPower(double power) {
        myMotor.setPower(power);
    }

    public double getTprTurn() {
        return tprTurn;
    }
    public double getTprNormal() {
        return tprNormal;
    }
    public void resetEncoder(){
        myMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    }

    public double getError() {
        return error;
    }
    public double getTpr() {
        return tprTurn;
    }
    public double getCurrPercentSpeed() {
        return currPercentSpeed;
    }
    public double getTpsSpeed() {
        return currentVelocity;
    }
    public double getMaxTps() {
        return maxTps;
    }
    public double getMeasuredVel() {
        return measuredVel;
    }
    public double getPosition() {
        return myMotor.getCurrentPosition();
    }
}