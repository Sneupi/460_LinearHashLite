import java.util.*;
import java.io.*;

/**
 * File:       prog22.java
 * Author:     Gabe Venegas
 * Course:     CSC 460
 * Instructor: Lester McCann
 * Due:        02/12/2026
 * 
 * The goal of this assignment is to take the binary index file created in 
 * prog1A, "Dataset2.bin", and the binary Linear Hash table created in prog21
 * "lhl.idx" and demonstrate using the linear hash table to lookup records of
 * our index file (by their primary) key in constant time, where we can then
 * fetch, read and display those records.
 */
public class prog22 {
    
    public static void main(String[] args) throws IOException {
        if (args.length != 2 || !args[0].endsWith(".bin") || !args[1].endsWith(".idx")) {
            System.out.println("Usage: java prog21.java <binaryIndexFile>.bin <linearHashLite>.idx");
            return;
        }

        RandomAccessFile db = new RandomAccessFile(args[0], "rw");
        RandomAccessFile lhl = new RandomAccessFile(args[1], "rw");
        BatRecord.init(db);
        LHL lhLite = new LHL(lhl);
        

        System.out.println("Input Data.entry IDs (whitespace delimit ints) to retrieve records: ");
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextInt()) {
            int dataEntry = scanner.nextInt();
            if (dataEntry == -1000) break; // end search loop

            Long location = lhLite.get(dataEntry);
            if (location != null) {

                db.seek(location);
                BatRecord record = (new BatRecord()).load();
                System.out.println(String.format("[%-" + BatRecord.getLenCountryRec() + "s]" +
                        "[%-" + BatRecord.getLenCaveSite() + "s]" +
                        "[%-" + BatRecord.getLenLatitude() + "s]",
                        record.getCountryRec(),
                        record.getCaveSite(),
                        record.getLatitude()));

            } else {
                System.out.println(dataEntry + " not found.");
            }
        }
        scanner.close();

        
        db.close();
        lhl.close();
    }
}
