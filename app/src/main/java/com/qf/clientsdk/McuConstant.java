package com.qf.clientsdk;

/* JADX INFO: loaded from: classes.dex */
public class McuConstant {
    public static final int CMD_ARM2MCU_ANDROID_STATUS = 16;
    public static final int CMD_ARM2MCU_AUDIO = 21;
    public static final int CMD_ARM2MCU_AUDIO_STATE_GET = 23;
    public static final int CMD_ARM2MCU_CANBUS = 64;
    public static final int CMD_ARM2MCU_HEADLIGHT = 22;
    public static final int CMD_ARM2MCU_MISC_C18_TYPE_SET = 24;
    public static final int CMD_ARM2MCU_MISC_C19_TYPE_GET = 25;
    public static final int CMD_ARM2MCU_POWEROFF = 17;
    public static final int CMD_ARM2MCU_RECOVERY = 18;
    public static final int CMD_ARM2MCU_UPGRADE_END = 51;
    public static final int CMD_ARM2MCU_UPGRADE_START = 48;
    public static final int CMD_CONTROL_INDEX = 5;
    public static final int CMD_DATA_INDEX = 6;
    public static final int CMD_DATA_LENGTH_INDEX = 3;
    public static final int CMD_MCU2ARM_ACC_STATUS = 36;
    public static final int CMD_MCU2ARM_AUDIO_TYPE = 23;
    public static final int CMD_MCU2ARM_CANBUS = 65;
    public static final int CMD_MCU2ARM_HANDBRAKE = 35;
    public static final int CMD_MCU2ARM_HEADLIGHT = 34;
    public static final int CMD_MCU2ARM_KEYCODE = 32;
    public static final int CMD_MCU2ARM_KEYCODE_EXT = 39;
    public static final int CMD_MCU2ARM_MISC_C19_TYPE = 25;
    public static final int CMD_MCU2ARM_UPGRADE_FAIL = 50;
    public static final int CMD_MCU2ARM_UPGRADE_INFO = 49;
    public static final int CMD_MCU2ARM_VERSION = 37;
    public static final int CMD_TYPE_ACK = 2;
    public static final int CMD_TYPE_CONTROL = 0;
    public static final int CMD_TYPE_INDEX = 4;
    public static final int CMD_TYPE_REQUEST = 1;
    public static final int MCU_CHECKSUM_START_INDEX = 1;
    public static final int MCU_CHECKSUM_START_OFFSET = 3;
    public static final int MCU_CMD_MIN_LENGTH = 8;
    public static final int MCU_CMD_STARTCODE = 255;
    public static final int MCU_HEADER_ARM2MCU = 253;
    public static final int MCU_HEADER_MCU2ARM = 254;
    public static final int VOLUME_DATA_LENGTH = 8;

    public static class CID_OX17_Data {
        public static final byte MUTE_STATE_TYPE = 1;
    }

    public static class CID_OX18_Data {
        public static final byte SET_ARM_REBOOT = 3;
        public static final byte SET_AWM_POWER_VOL = 2;
        public static final byte SET_CAN_UART_BPS = 5;
        public static final byte SET_REQUEST_PLUGIN_TUNER = 7;
        public static final byte SET_RESET_AUDIO = 6;
        public static final byte SET_STEER_KEY = 1;
    }

    public static class CID_OX19_Data {
        public static final byte GET_AMP_POWER_VOL = 2;
        public static final byte GET_STEER_KEY = 1;
    }

    public static class CID_OX1A_Data {
        public static final byte CAMERA_360_KEY_BACK = 2;
        public static final byte CAMERA_360_KEY_DOWN = 8;
        public static final byte CAMERA_360_KEY_LEFT = 9;
        public static final byte CAMERA_360_KEY_OK = 11;
        public static final byte CAMERA_360_KEY_POWER = 1;
        public static final byte CAMERA_360_KEY_RIGHT = 10;
        public static final byte CAMERA_360_KEY_UP = 7;
        public static final byte CAMERA_360_KEY_VIEW_BACK = 6;
        public static final byte CAMERA_360_KEY_VIEW_FRONT = 5;
        public static final byte CAMERA_360_KEY_VIEW_LEFT = 3;
        public static final byte CAMERA_360_KEY_VIEW_RIGHT = 4;
    }
}

