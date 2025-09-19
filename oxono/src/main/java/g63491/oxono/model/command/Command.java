package g63491.oxono.model.command;

import g63491.oxono.model.model.Mark;

/**
 * Interface representing a command in the Oxono game.
 * Commands can be executed and unexecuted, and they track the mark that was moved.
 */
public interface Command {

    /**
     * Executes the command.
     */
    void execute();

    /**
     * Unexecutes (reverses) the command.
     */
    void unexecute();

    /**
     * Retrieves the mark that was moved by the command.
     *
     * @return The mark that was moved.
     */
    Mark getMovedMark();
}