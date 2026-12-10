package com.mycompany.general;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

public class General {

    public static void main(String[] args) {
        args = new String[1];
        args[0] = "C:/Users/georg/Downloads/home/";
        
        try (Scanner input = new Scanner(System.in)) {
            String folder;

            if (args.length > 0) {
                folder = args[0];
            } else {
                System.out.println("Enter the folder path:");
                folder = input.nextLine().trim();

                // Allow a Windows path pasted with surrounding quotes.
                if (folder.startsWith("\"") && folder.endsWith("\"")) {
                    folder = folder.substring(1, folder.length() - 1);
                }
            }

            Path root = Path.of(folder).toAbsolutePath().normalize();

            if (!Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)) {
                System.out.println("Not a valid folder: " + root);
                return;
            }

            List<Path> toDelete = new ArrayList<>();

            // Symbolic links are skipped and never followed.
            try (Stream<Path> paths = Files.walk(root)) {
                paths.filter(path ->
                        Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                     .filter(path ->
                        !path.getFileName().toString().equals("index.html"))
                     .forEach(toDelete::add);
            }

            toDelete.sort(Path::compareTo);

            System.out.println("\nFolder: " + root);
            System.out.println("Files to delete: " + toDelete.size());

            for (Path path : toDelete) {
                System.out.println("DELETE: " + root.relativize(path));
            }

            if (toDelete.isEmpty()) {
                System.out.println("Nothing to delete.");
                return;
            }

            System.out.println(
                "\nThis includes CSS, JavaScript, images and all other files."
            );
            System.out.print("Type DELETE to permanently delete these files: ");

            if (!input.nextLine().equals("DELETE")) {
                System.out.println("Cancelled. No files were deleted.");
                return;
            }

            int deleted = 0;
            int failed = 0;

            for (Path path : toDelete) {
                try {
                    if (Files.deleteIfExists(path)) {
                        deleted++;
                    }
                } catch (IOException | SecurityException e) {
                    failed++;
                    System.err.println(
                        "Could not delete " + path + ": " + e.getMessage()
                    );
                }
            }

            System.out.printf(
                "%nFinished. Deleted: %d. Failed: %d.%n",
                deleted, failed
            );

        } catch (IOException | RuntimeException e) {
            System.err.println("Stopped: " + e.getMessage());
        }
    }
}