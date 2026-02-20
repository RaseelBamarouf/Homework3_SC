import java.io.*;
import java.util.*;

public class LibraryBookTracker {
    private static List<Book> inventory = Collections.synchronizedList(new ArrayList<>());
    private static int recordsCount = 0;
    private static int errorCount = 0;
    private static int searchResults = 0;
    private static int booksAdded = 0;public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("ERROR: YOU MUST ENTER THE FILE NAME AND THE OPERATION");
            return;
        }

    String fileName = args[0];
    String operation = args[1];

        // Thread 1: FileReader 
        Thread fileThread = new Thread(new Runnable() {
            @Override
            public void run() {
            try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
            try {
                 String[] parts = line.split(":");
                 if (parts.length == 4) {
                 inventory.add(new Book(parts[0].trim(), parts[1].trim(), 
                     parts[2].trim(), Integer.parseInt(parts[3].trim())));
                                recordsCount++;
                            } else {
                                errorCount++;
                            }
                        } catch (Exception e) {
                            errorCount++;
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Error reading file: " + e.getMessage());
                }
            }
        });

        // Thread 2: Operation Analyzer
        Thread opThread = new Thread(new Runnable() {
            @Override
            public void run() {
                boolean found = false;
                
              
                for (Book b : inventory) {
                    if (b.getTitle().toLowerCase().contains(operation.toLowerCase()) || 
                        b.getIsbn().equals(operation)) {
                        if (!found) { // Header for search results
                            System.out.println("\nSearch Results:");
                            System.out.println("Title                | Author          | ISBN          | Copies");
                            System.out.println("----------------------------------------------------------------");
                        }
                        System.out.println(b.toString());
                        searchResults++;
                        found = true;
                    }
                }
                
                if (!found && operation.contains(":")) {
                    try {
                        String[] parts = operation.split(":");
                        if (parts.length == 4) {
                            
                            try (FileWriter writer = new FileWriter(fileName, true)) {
                                writer.write("\n" + operation);
                                booksAdded++;
                                System.out.println("\nSuccessfully added: " + parts[0]);
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("Error writing to file: " + e.getMessage());
                    }
                }
            }
        });

      try {
            fileThread.start();
            fileThread.join(); // WAIT - Thread 1 finishes completely

            opThread.start();
            opThread.join(); // WAIT - Thread 2 finishes
        } catch (InterruptedException e) {
            System.out.println("Thread execution interrupted: " + e.getMessage());
        }

        System.out.println("\nRecords read: " + recordsCount);
        System.out.println("Errors: " + errorCount);
        System.out.println("Search results: " + searchResults);
        System.out.println("Books added: " + booksAdded);
        System.out.println("Thank you for using the Library Book Tracker.");
    }
}