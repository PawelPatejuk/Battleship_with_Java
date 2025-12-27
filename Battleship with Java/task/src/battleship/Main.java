package battleship;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static Scanner scanner = new Scanner(System.in);

    public static String[][] mapPlayer1 = new String[11][11];
    public static String[][] mapPlayer2 = new String[11][11];
    public static String[][] mapPlayer1Fog = new String[11][11];
    public static String[][] mapPlayer2Fog = new String[11][11];

    public static int totalPlayer1 = 5 + 4 + 3 + 3 + 2;
    public static int totalPlayer2 = 5 + 4 + 3 + 3 + 2;

    public static int currentPlayer = 1;

    public static void initialize(String[][] m) {
        for (int row = 0; row < 11; row++) {
            for (int col = 0; col < 11; col++) {
                m[row][col] = "";
            }
        }
        for (int i = 1; i < 11; i++) m[0][i] = Integer.toString(i);
        for (int row = 1; row < 11; row++) {
            m[row][0] = Character.toString((char) ('A' + row - 1));
            for (int col = 1; col < 11; col++) m[row][col] = "~";
        }
    }

    public static void printMap(String[][] m) {
        System.out.print("  ");
        for (int i = 1; i <= 10; i++) System.out.print(i == 10 ? i : i + " ");
        System.out.println();
        for (int row = 1; row <= 10; row++) {
            System.out.print(m[row][0] + " ");
            for (int col = 1; col <= 10; col++) System.out.print(col == 10 ? m[row][col] : m[row][col] + " ");
            System.out.println();
        }
    }

    public static boolean isAdjecent(int row, int col, String[][] m) {
        for (int r = row - 1; r <= row + 1; r++) {
            for (int c = col - 1; c <= col + 1; c++) {
                if (r >= 1 && r <= 10 && c >= 1 && c <= 10 && m[r][c].equals("O")) return true;
            }
        }
        return false;
    }

    public static void enterCoordinates(String[][] m) {
        String[] shipNames = {"Aircraft Carrier", "Battleship", "Submarine", "Cruiser", "Destroyer"};
        int[] shipCells = {5, 4, 3, 3, 2};

        for (int i = 0; i < 5; i++) {
            System.out.println();
            System.out.println("Enter the coordinates of the " + shipNames[i] + " (" + shipCells[i] + " cells):");
            System.out.println();

            while (true) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) { System.out.println("Error! Wrong ship location! Try again:\n"); continue; }

                String[] coordinates = line.split("\\s+");
                if (coordinates.length != 2) { System.out.println("Error! Wrong ship location! Try again:\n"); continue; }

                boolean flag = false;
                for (String c : coordinates) {
                    if (c.length() < 2) { flag = true; break; }
                    char ch = c.charAt(0);
                    if (ch < 'A' || ch > 'J') { flag = true; break; }
                    try { int num = Integer.parseInt(c.substring(1)); if (num < 1 || num > 10) { flag = true; break; } }
                    catch (NumberFormatException e) { flag = true; break; }
                }
                if (flag) { System.out.println("Error! Wrong ship location! Try again:\n"); continue; }

                char letter1 = coordinates[0].charAt(0);
                char letter2 = coordinates[1].charAt(0);
                int num1 = Integer.parseInt(coordinates[0].substring(1));
                int num2 = Integer.parseInt(coordinates[1].substring(1));

                if (letter1 != letter2 && num1 != num2) { System.out.println("Error! Wrong ship location! Try again:\n"); continue; }

                int length = Math.max(Math.abs(num1 - num2), Math.abs(letter1 - letter2)) + 1;
                if (length != shipCells[i]) { System.out.println("Error! Wrong length of the " + shipNames[i] + "! Try again:\n"); continue; }

                ArrayList<Integer> coordinatesRows = new ArrayList<>();
                ArrayList<Integer> coordinatesCols = new ArrayList<>();

                for (int j = 0; j < length; j++) {
                    if (letter1 == letter2) { coordinatesRows.add(letter1 - 'A' + 1); coordinatesCols.add(num1 > num2 ? num1 - j : num1 + j); }
                    else { coordinatesCols.add(num1); coordinatesRows.add(letter1 > letter2 ? letter1 - j - 'A' + 1 : letter1 + j - 'A' + 1); }
                }

                boolean bad = false;
                for (int j = 0; j < coordinatesRows.size(); j++) {
                    int r = coordinatesRows.get(j), c = coordinatesCols.get(j);
                    if (!m[r][c].equals("~") || isAdjecent(r, c, m)) { bad = true; break; }
                }
                if (bad) { System.out.println("Error! You placed it too close to another one or overlapping. Try again:\n"); continue; }

                for (int j = 0; j < coordinatesRows.size(); j++) m[coordinatesRows.get(j)][coordinatesCols.get(j)] = "O";
                System.out.println();
                printMap(m);
                break;
            }
        }
    }

    public static boolean isSank(int row, int col, String[][] m) {
        int r = row - 1; while (r >= 1) { if (m[r][col].equals("O")) return false; if (!m[r][col].equals("X")) break; r--; }
        r = row + 1; while (r <= 10) { if (m[r][col].equals("O")) return false; if (!m[r][col].equals("X")) break; r++; }
        int c = col - 1; while (c >= 1) { if (m[row][c].equals("O")) return false; if (!m[row][c].equals("X")) break; c--; }
        c = col + 1; while (c <= 10) { if (m[row][c].equals("O")) return false; if (!m[row][c].equals("X")) break; c++; }
        return true;
    }

    public static void playerShot(int player) {
        String[][] opponentMap = (player == 1) ? mapPlayer2 : mapPlayer1;
        String[][] fog = (player == 1) ? mapPlayer1Fog : mapPlayer2Fog;

        while (true) {
            String shot = scanner.nextLine().trim();
            if (shot.isEmpty()) { System.out.println("Error! You entered the wrong coordinates! Try again:"); continue; }
            char ch = shot.charAt(0);
            int num;
            try { num = Integer.parseInt(shot.substring(1)); }
            catch (NumberFormatException e) { System.out.println("Error! You entered the wrong coordinates! Try again:"); continue; }
            if (ch < 'A' || ch > 'J' || num < 1 || num > 10) { System.out.println("Error! You entered the wrong coordinates! Try again:"); continue; }

            int row = ch - 'A' + 1, col = num;
            if (opponentMap[row][col].equals("O")) {
                opponentMap[row][col] = "X"; fog[row][col] = "X"; printMap(fog);
                if (isSank(row, col, opponentMap)) { System.out.println("\nYou sank a ship! Specify a new target:"); }
                else { System.out.println("\nYou hit a ship!"); }
                if (player == 1) totalPlayer2--; else totalPlayer1--; break;
            } else if (opponentMap[row][col].equals("~")) {
                opponentMap[row][col] = "M"; fog[row][col] = "M"; printMap(fog);
                System.out.println("\nYou missed!"); break;
            } else { printMap(fog); System.out.println("\nYou missed!"); break; }
        }
    }

    public static void game() {
        while (totalPlayer1 > 0 && totalPlayer2 > 0) {
            System.out.println("\nPress Enter and pass the move to another player\n...");
            scanner.nextLine();

            if (currentPlayer == 1) {
                printMap(mapPlayer1Fog); System.out.println("---------------------"); printMap(mapPlayer1);
                System.out.println("\nPlayer 1, it's your turn:\n"); playerShot(1); currentPlayer = 2;
            } else {
                printMap(mapPlayer2Fog); System.out.println("---------------------"); printMap(mapPlayer2);
                System.out.println("\nPlayer 2, it's your turn:\n"); playerShot(2); currentPlayer = 1;
            }
        }
    }

    public static void main(String[] args) {
        initialize(mapPlayer1); initialize(mapPlayer2); initialize(mapPlayer1Fog); initialize(mapPlayer2Fog);

        System.out.println("Player 1, place your ships on the game field\n");
        printMap(mapPlayer1); enterCoordinates(mapPlayer1);

        System.out.println("\nPress Enter and pass the move to another player\n..."); scanner.nextLine();

        System.out.println("Player 2, place your ships on the game field\n");
        printMap(mapPlayer2); enterCoordinates(mapPlayer2);

        game();
        System.out.println("\nYou sank the last ship. You won. Congratulations!");
    }
}
