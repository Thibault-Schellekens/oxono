package g63491.oxono.controller;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum OxonoParser {

    AI_MOVE(""),
    MOVE_TOTEM("^move\\s+totem\\s+([XO])\\s+([0-5])\\s+([0-5])$"),
    PLACE_PAWN("^place\\s+pawn\\s+([0-5])\\s+([0-5])$"),
    SHOW_MOVES("^show\\s+moves\\s+([XO])$"),
    SHOW_PLACEMENTS("^show\\s+placements\\s+([XO])$"),
    UNDO("^undo$"),
    REDO("^redo$"),
    HELP("^help$"),
    GIVE_UP("^giveup$"),
    QUIT("^quit$");

    private final String regex;

    OxonoParser(String regex) {
        this.regex = regex;
    }

    public String getRegex() {
        return regex;
    }

    boolean matches(String command) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(command);
        return matcher.matches();
    }

}
