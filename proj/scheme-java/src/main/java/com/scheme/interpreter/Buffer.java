package com.scheme.interpreter;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

/**
 * Buffer provides token-by-token reading from Scheme source.
 * Works with both file input and interactive REPL input.
 */
public class Buffer {

    private final Iterator<List<Object>> linesIter;
    private List<Object> currentLine;
    private int index;
    private boolean interactive;
    private final Scanner scanner;

    /**
     * Create a buffer from pre-tokenized lines.
     */
    public Buffer(Iterator<List<Object>> linesIter, boolean interactive) {
        this.linesIter = linesIter;
        this.currentLine = new ArrayList<>();
        this.index = 0;
        this.interactive = interactive;
        this.scanner = null;
        // Prime the buffer with the first line
        advance();
    }

    /**
     * Create an interactive buffer reading from System.in.
     */
    public Buffer(Scanner scanner) {
        this.linesIter = null;
        this.currentLine = new ArrayList<>();
        this.index = 0;
        this.interactive = true;
        this.scanner = scanner;
    }

    /**
     * Returns true if there are more tokens on the current line.
     */
    public boolean moreOnLine() {
        return index < currentLine.size();
    }

    /**
     * Remove and return the first token from the current line.
     * If the current line is exhausted, reads the next line.
     * Returns null at EOF.
     */
    public Object popFirst() {
        while (!moreOnLine()) {
            if (interactive && scanner != null) {
                if (!advanceInteractive()) {
                    return null;
                }
            } else if (linesIter != null) {
                if (!advance()) {
                    return null;
                }
            } else {
                return null;
            }
        }
        return currentLine.get(index++);
    }

    /**
     * Advance to the next pre-tokenized line.
     */
    private boolean advance() {
        if (linesIter.hasNext()) {
            currentLine = linesIter.next();
            index = 0;
            return true;
        }
        return false;
    }

    /**
     * Read and tokenize the next line from interactive input.
     */
    private boolean advanceInteractive() {
        if (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            currentLine = Tokenizer.tokenizeLine(line);
            index = 0;
            return true;
        }
        return false;
    }
}
