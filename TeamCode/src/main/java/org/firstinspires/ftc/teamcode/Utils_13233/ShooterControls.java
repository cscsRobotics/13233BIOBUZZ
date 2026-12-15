package org.firstinspires.ftc.teamcode.Utils_13233;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
@Config
public class ShooterControls {
    int yawTargetPos;
    int yawMin = 0;
    int yawMax = 296;

    public static double kP = 0.00877;
    public static double kI = 0.0;
    public static double kD = 0.00215;
    public static double kF = 0.00456;

    Servo hood;

    /**
     *
     * @param degrees value in degrees for the servo position
     * @return converted value of the degrees to setPosition() value for the servo
     */
    private static double degTo300DegServoPos(double degrees) {
        return degrees / 300;
    }

    private void initSetToPositionMotor(DcMotor motor) {
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        motor.setTargetPosition(0);
        motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        motor.setPower(1);
    }

    public void initAllMotors(DcMotor yawMotor, DcMotorEx flywheel) {
        initSetToPositionMotor(yawMotor);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setVelocityPIDFCoefficients(kP,kI,kD,kF);

        //flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    }

    public void initServos(Servo hoodInput) {
        hood = hoodInput;
    }

    public int getMoveAmount(float controllerInput) {
        return (int) (controllerInput * 100) / 10; // cast the input from a controller to an int
    }

    public double getFlyWheelSpeed(DcMotorEx flywheel) {
        // Since the flywheel is a 1:1 motor it does not need to get convert its ticks back to base
        return (flywheel.getVelocity() / 28) * 60;
    }

    public void manualSetPower(DcMotorEx flywheel, float power) {
        flywheel.setPower(power);
    }

    public void manualSetPower(DcMotorEx flywheel, boolean power) {
        if (power) {
            flywheel.setPower(1.0);
        } else {
            flywheel.setPower(0.0);
        }
    }

    /**
     * Sets the  velocity you wish to use for the flywheel currently hardwired for 6000 rpm 1:1
     * yellow jacket motor
     *
     * @param flywheel the motor you wish to use as the flywheel
     * @param power    the motor speed as a precent 0-100
     */
    public void setVelocity(DcMotorEx flywheel, double power) {
        flywheel.setVelocity(power * 60);
    }

    public void setVelocity(DcMotorEx flywheel, boolean isActive) {
        flywheel.setVelocity((isActive) ? 1000 : 0);//THIS IS NOT RPM ITS TICKS. 2800==6000RPM
    }
    public void setReverseVelocity(DcMotorEx flywheel, boolean isActive) {//reverse button if ball gets stuck in throat
        flywheel.setVelocity((isActive) ? -6000 : 0);
    }

    public void adjustYaw(int input, DcMotor motor) {
        // resets each time the function is called
        yawTargetPos = yawTargetPos + input;

        // deal with min and max
        if (yawTargetPos > yawMax) yawTargetPos = yawMin;
        else if (yawTargetPos < yawMin) yawTargetPos = yawMax;

        motor.setTargetPosition(yawTargetPos);
    }


    public void moveHood(double degrees) {
        hood.setPosition(degTo300DegServoPos(degrees));
    }
}
