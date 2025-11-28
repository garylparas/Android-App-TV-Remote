package com.example.tvremote.domain.model

enum class RemoteButton(val displayName: String, val icon: String? = null) {
    POWER("Power", "power_settings_new"),
    VOLUME_UP("Vol +", "volume_up"),
    VOLUME_DOWN("Vol -", "volume_down"),
    MUTE("Mute", "volume_off"),
    CHANNEL_UP("CH +", "keyboard_arrow_up"),
    CHANNEL_DOWN("CH -", "keyboard_arrow_down"),

    // Navigation
    UP("Up", "arrow_upward"),
    DOWN("Down", "arrow_downward"),
    LEFT("Left", "arrow_back"),
    RIGHT("Right", "arrow_forward"),
    OK("OK", "check_circle"),

    // Menu controls
    MENU("Menu", "menu"),
    HOME("Home", "home"),
    BACK("Back", "arrow_back"),
    EXIT("Exit", "close"),
    SOURCE("Source", "input"),
    INFO("Info", "info"),

    // Number pad
    NUM_0("0"),
    NUM_1("1"),
    NUM_2("2"),
    NUM_3("3"),
    NUM_4("4"),
    NUM_5("5"),
    NUM_6("6"),
    NUM_7("7"),
    NUM_8("8"),
    NUM_9("9"),

    // Smart TV / Apps
    SMART_HUB("Smart Hub", "apps"),
    APPS("Apps", "apps"),
    NETFLIX("Netflix"),
    YOUTUBE("YouTube"),
    AMAZON("Prime Video"),
    GUIDE("Guide", "tv"),
    TOOLS("Tools", "build"),

    // Playback
    PLAY("Play", "play_arrow"),
    PAUSE("Pause", "pause"),
    STOP("Stop", "stop"),
    REWIND("Rewind", "fast_rewind"),
    FAST_FORWARD("Fast Forward", "fast_forward"),
    RECORD("Record", "fiber_manual_record"),

    // Color buttons
    RED("Red"),
    GREEN("Green"),
    YELLOW("Yellow"),
    BLUE("Blue"),

    // Additional
    SLEEP("Sleep", "bedtime"),
    SUBTITLE("Subtitle", "subtitles"),
    AUDIO("Audio", "audiotrack"),
    SETTINGS("Settings", "settings")
}
