package com.gym.main;

import java.util.Scanner;

public class AppLauncher {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("Select mode:");
        System.out.println("1. Text-based Interface (TBI)");
        System.out.println("2. Graphical User Interface (GUI)");
        System.out.print("Choice: ");
        int choice = in.nextInt();

        if (choice == 1) {
            GymApp.main(args);
        } else if (choice == 2) {
            GymGUI.main(args);
        } else {
            System.out.println("Invalid option. Exiting...");
        }
        in.close();
    }
}
