import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

/*
 * Class: CMSC203
 * Instructor:Grigoriy Grinberg
 * Description: Assignment 1 - Grade Calculator
 * Name: William Binder
 * Date:2/8/26
 * Platform/compiler: Mac / VS Code
 * I pledge that I have completed the programming assignment independently.
 */

public class GradeCalculator {
    public static void main(String[] args) throws Exception {

        // DISPLAY program title
        System.out.println("========================================");
        System.out.println("   CMSC203 Project 1 - Grade Calculator");
        System.out.println("========================================");
        System.out.println();

        // READ config (or use defaults)
        System.out.println("Loading configuration from gradeconfig.txt ...");

        String courseName = "Default Course";
        int numCategories = 3;

        // store categories in a simple string: name:weight;name:weight;...
        String configPairs = "Projects:40;Quizzes:30;Exams:30;";
        boolean defaultUsed = true;

        File configFile = new File("gradeconfig.txt");
        if (configFile.exists()) {
            Scanner configIn = new Scanner(configFile);

            courseName = configIn.nextLine();     // course name (may include spaces)
            numCategories = configIn.nextInt();   // number of categories

            int sumWeights = 0;
            String tempPairs = "";

            for (int i = 0; i < numCategories; i++) {
                String catName = configIn.next();
                int weight = configIn.nextInt();
                sumWeights += weight;
                tempPairs = tempPairs + catName + ":" + weight + ";";
            }

            configIn.close();

            if (sumWeights == 100) {
                configPairs = tempPairs;
                defaultUsed = false;
                System.out.println("Configuration loaded successfully.");
            } else {
                System.out.println("Configuration invalid. Using default configuration.");
            }
        } else {
            System.out.println("Configuration missing. Using default configuration.");
        }

        System.out.println();
        System.out.println("Using input file: grades_input.txt");
        System.out.println("Using output file: grades_report.txt");
        System.out.println();
        System.out.println("Reading student scores...");
        System.out.println();

        // READ student input (or stop)
        File gradesFile = new File("grades_input.txt");
        if (!gradesFile.exists()) {
            System.out.println("Error: grades_input.txt missing or unreadable.");
            System.out.println("Programmer: William Binder");
            return;
        }

        Scanner inFile = new Scanner(gradesFile);

        // first name, last name (each on its own line)
        String firstName = inFile.nextLine().trim();
        String lastName = inFile.nextLine().trim();

        System.out.println("Student: " + firstName + " " + lastName);
        System.out.println("Course: " + courseName);
        System.out.println();
        System.out.println("Category Results:");

        String report = "";
        report = report + "Student: " + firstName + " " + lastName + "\n";
        report = report + "Course: " + courseName + "\n\n";
        report = report + "Category Results:\n";

        // loop categories to compute averages and weighted overall
        double overallAverage = 0.0;

        Scanner configIter = new Scanner(configPairs);
        configIter.useDelimiter("[:;]");

        for (int i = 0; i < numCategories; i++) {
            String configCat = configIter.next().trim();
            int weight = Integer.parseInt(configIter.next().trim());

            // read category block from file (3 lines)
            String fileCat = inFile.nextLine().trim();
            int numScores = Integer.parseInt(inFile.nextLine().trim());
            String scoresLine = inFile.nextLine();

            double sum = 0.0;
            int count = 0;

            Scanner scoreScan = new Scanner(scoresLine);
            while (count < numScores) {
                double score = 0.0;

                if (scoreScan.hasNextDouble()) {
                    score = scoreScan.nextDouble();
                }

                // simple validation for score
                if (score < 0 || score > 100) {
                    score = 0;
                }

                sum += score;
                count++;
            }
            scoreScan.close();

            double avg = (numScores == 0) ? 0.0 : (sum / numScores);

            if (!fileCat.equals(configCat)) {
                String line = "  " + configCat + " (" + weight + "%): SKIPPED (name mismatch)";
                System.out.println(line);
                report = report + line + "\n";
            } else {
                overallAverage += avg * (weight / 100.0);

                String line = "  " + configCat + " (" + weight + "%): average = " + String.format("%.2f", avg);
                System.out.println(line);
                report = report + line + "\n";
            }
        }

        inFile.close();
        configIter.close();

        // ask Y/N for +/- with validation
        Scanner keyboard = new Scanner(System.in);
        System.out.print("Apply +/- grading? (Y/N): ");
        String ans = keyboard.nextLine().trim();

        while (!ans.equalsIgnoreCase("Y") && !ans.equalsIgnoreCase("N")) {
            System.out.print("Apply +/- grading? (Y/N): ");
            ans = keyboard.nextLine().trim();
        }

        boolean usePlusMinus = ans.equalsIgnoreCase("Y");

        // determine letter grade (A/B/C/D/F)
        String baseGrade;
        if (overallAverage >= 90) baseGrade = "A";
        else if (overallAverage >= 80) baseGrade = "B";
        else if (overallAverage >= 70) baseGrade = "C";
        else if (overallAverage >= 60) baseGrade = "D";
        else baseGrade = "F";

        // optional +/- (simple rule, consistent)
        String finalGrade = baseGrade;
        if (usePlusMinus && !baseGrade.equals("F")) {
            double decimal = overallAverage - (int) overallAverage;
            if (decimal >= 0.50) finalGrade = baseGrade + "+";
            else if (decimal <= 0.10) finalGrade = baseGrade + "-";
        }

        System.out.println();
        System.out.println("Overall numeric average: " + String.format("%.2f", overallAverage));
        System.out.println("Base letter grade: " + baseGrade);
        System.out.println("Final letter grade: " + finalGrade);
        System.out.println();
        System.out.println("Summary written to grades_report.txt");
        System.out.println("Program complete. Goodbye!");
        System.out.println("Programmer: William Binder");

        report = report + "\nOverall numeric average: " + String.format("%.2f", overallAverage) + "\n";
        report = report + "Base letter grade: " + baseGrade + "\n";
        report = report + "Final letter grade: " + finalGrade + "\n";
        report = report + "Default configuration used: " + (defaultUsed ? "Yes" : "No") + "\n";
        report = report + "Programmer: William Binder\n";

        // display and write results
        FileWriter out = new FileWriter("grades_report.txt");
        out.write(report);
        out.close();

        keyboard.close();
    }
}