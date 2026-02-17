import java.util.*;
import java.io.*;

/**
 * File:       prog21.java
 * Author:     Gabe Venegas
 * Course:     CSC 460
 * Instructor: Lester McCann
 * Due:        02/12/2026
 * 
 * The goal of this assignment is to take the binary index file created in 
 * prog1A and index it using a "lite" version of a Linear Hash table. The
 * implementation details of the Linear Hash Lite algorithm and structure
 * can be found in the file LHL.java. This program simply uses that class
 * as a utility to build the linear hash table to a binary file of our
 * choosing, "lhl.idx". Once the table is created, it allows us to search
 * our large database (bin index file) in constant O(1) time by primary_key
 * (for BatRecords this is the Data.entry field). Examples of searching this
 * table/file can be found in the next program prog22.java.
 */
public class prog21 {

    private static final String idxFilePath = "lhl.idx";

    public static void main(String[] args) throws IOException {

        if (args.length != 1 || !args[0].endsWith(".bin")) {
            System.out.println("Usage: java prog21.java <filename>.bin");
            return;
        }

        RandomAccessFile db = new RandomAccessFile(args[0], "rw");
        BatRecord.init(db);
        boolean idxExists = (new File(idxFilePath)).exists();
        RandomAccessFile lhl = new RandomAccessFile(idxFilePath, "rw");

        if (idxExists) {
            System.out
                    .println(idxFilePath + " already exists...Skipping creation. Must delete existing file to remake.");
        } else {
            LHL hashTable = new LHL(lhl);
            System.out.println("Indexing DB records iteratively to this LHL");
            for (long i = 0; i < BatRecord.count(); i++) {
                long record_ptr = i * BatRecord.size();
                int record_key = BatRecord.readDataEntry(record_ptr);
                hashTable.put(record_key, record_ptr);
                printProgress(i, BatRecord.count());
            }

        }

        System.out.println("Printing some statistics on this LHL...");
        System.out.println("# Buckets: " + LHL.getBucketCount(lhl) + " H:" + LHL.getH(lhl));
        
        List<Integer> bucketOccupancy = new ArrayList<>();
        for (int i = 0; i < LHL.getBucketCount(lhl); i++) {
            lhl.seek(i * Bucket.BYTES);
            bucketOccupancy.add(lhl.readInt());
        }
        Collections.sort(bucketOccupancy);
        
        System.out.println("Lowest occupancy bucket: " + bucketOccupancy.get(0) + " records");
        System.out.println("Highest occupancy bucket: " + bucketOccupancy.get(bucketOccupancy.size()-1) + " records");
        
        double mean = bucketOccupancy.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        System.out.println("Mean bucket occupancy: " + mean + " records");
        System.out.println("Median bucket occupancy: " + bucketOccupancy.get(bucketOccupancy.size() / 2) + " records");
        
    }

    static void printProgress(long current, long total) {
        int width = 40; // progress bar width in chars
        int filled = (int) (current * width / total);

        String bar = "=".repeat(filled) + " ".repeat(width - filled);

        System.out.print(
                "\r\033[2K[" + bar + "] " + current + " / " + total + " records indexed");
        System.out.flush();
    }

}
