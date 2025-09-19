package g63491.oxono.model.command;

import java.util.Stack;

/**
 * Manages the execution, undo, and redo of commands in the Oxono game.
 * Uses two stacks to keep track of executed and undone commands.
 */
public class CommandManager {

    private Stack<Command> undoStack;
    private Stack<Command> redoStack;

    /**
     * Constructs a new CommandManager with empty undo and redo stacks.
     */
    public CommandManager() {
        undoStack = new Stack<>();
        redoStack = new Stack<>();
    }

    /**
     * Executes the given command and pushes it onto the undo stack.
     * Clears the redo stack.
     *
     * @param command The command to execute.
     */
    public void do_(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    /**
     * Undoes the last executed command and pushes it onto the redo stack.
     *
     * @return The command that was undone, or null if there are no commands to undo.
     */
    public Command undo() {
        if (!undoStack.empty()) {
            Command command = undoStack.pop();
            command.unexecute();
            redoStack.push(command);
            return command;
        }
        return null;
    }

    /**
     * Redoes the last undone command and pushes it onto the undo stack.
     *
     * @return The command that was redone, or null if there are no commands to redo.
     */
    public Command redo() {
        if (!redoStack.empty()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
            return command;
        }
        return null;
    }

    /**
     * Retrieves the command at the top of the undo stack without removing it.
     *
     * @return The command at the top of the undo stack.
     */
    public Command getUndoPeek() {
        return undoStack.peek();
    }

    /**
     * Checks if there are any commands that can be undone.
     *
     * @return True if there are commands to undo, false otherwise.
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Checks if there are any commands that can be redone.
     *
     * @return True if there are commands to redo, false otherwise.
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}