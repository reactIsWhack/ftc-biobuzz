package org.firstinspires.ftc.teamcode.Utils;

import com.qualcomm.robotcore.util.ReadWriteFile;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;

import java.io.File;

public class FileUtil {
    private static final String ticksFileName = "motorTicks.txt";
    private static final File file = AppUtil.getInstance().getSettingsFile(ticksFileName);
    public static int readMotorTicks() {
        if (!file.exists()) {
            return 0;
        }

        String ticksString = ReadWriteFile.readFile(file).trim();
        return Integer.parseInt(ticksString);
    }

    public static void writeMotorTicks(int ticks) {
        if (!file.exists()) return;

        ReadWriteFile.writeFile(file, String.valueOf(ticks));
    }
}
