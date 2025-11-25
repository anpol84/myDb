package org.example;

import org.example.parser.SQLInterpreter;

public class Main {
    public static void main(String[] args) {
        SQLInterpreter interpreter = new SQLInterpreter();
        interpreter.start();
    }
}