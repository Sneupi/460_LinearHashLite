import java.io.*;
import java.util.*;
import java.util.regex.*;

/**
 * File:       prog1A.java
 * Author:     Gabe Venegas
 * Course:     CSC 460
 * Instructor: Lester McCann
 * Due:        01/29/2026
 * 
 * The goal of this assignment is to successfully translate the provided CSV 
 * (Dataset2.csv) containing data on bat caves around the globe into an 
 * indexible binary file containing uniform-sized records of this same data.
 * 
 * The approach taken involves creating Java objects that mirror 
 * this record type, with additional methods for these objects to
 * persist themselves between a binary RandomAccessFile file. 
 * 
 * The structure of the bin file created is as follows:
 * | BatRecord1 |     ...    | BatRecordN | some metadata | EOF
 * 
 * The CSV is read in line-by-line with each field cast to BatRecord objects,
 * while simultaneously determining the longest string value of each column
 * to help inform writing each record to the binary index file.
 */
public class prog1A {

    // required file for assignment
    static final String csvpath = "Dataset2.csv";
    static final String binpath = "Dataset2.bin";

    public static void main(String[] args) throws Exception {
        RandomAccessFile raf;
        if (!(new File(csvpath).exists())) {
            throw new Exception("Assignment requires file " + csvpath);
        }
        // If bin already created then skip creation
        else if ((new File(binpath)).exists()) {
            System.out.println("Skipping creation of " + binpath + ". Must delete existing file to remake.");
        }
        // create bin from csv
        else {
            System.out.println("Read records from CSV");
            // parse lines into lists of tokens
            List<List<String>> csvRows = readCSV();
            // cast each list of tokens to BatRecord
            List<BatRecord> rows = getBatRecords(csvRows);
            // deduce max str lens and save to raf
            raf = new RandomAccessFile(binpath, "rw");
            saveLengths(csvRows, raf);
            // load length metadata into class 
            BatRecord.init(raf);

            System.out.println("Lens: " + BatRecord.getLengths() + " Row count: " + BatRecord.count());

            System.out.println("List: Print first 10 records");
            for (int i = 0; i < 10; i++) {
                System.out.println(rows.get(i));
            }

            System.out.println("Sort by Data.entry");
            rows.sort(Comparator.comparing(BatRecord::getDataEntry));

            System.out.println("Dump records & metadata to BIN");
            raf.seek(0);
            for (int i = 0; i < rows.size(); i++)
                rows.get(i).save();
            BatRecord.saveLengths();
            raf.close();
        }

        raf = new RandomAccessFile(binpath, "rw");
        BatRecord.init(raf);
        System.out.println("Read BIN metadata");
        System.out.println("Lens: " + BatRecord.getLengths() + ", Row count: " + BatRecord.count() + ", Row Size (bytes): "
                + BatRecord.size());

        System.out.println("Bin: Print first 10 records");
        raf.seek(0);
        for (int i = 0; i < 10; i++) {
            BatRecord record = new BatRecord();
            record.load();
            System.out.println(record);
        }
        raf.close();
    }

    static List<List<String>> readCSV() throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(csvpath));
        br.readLine(); // skip headers

        String line;
        List<List<String>> csvRows = new ArrayList<>();

        // parse lines into lists of tokens
        while ((line = br.readLine()) != null) {
            List<String> tokens = parse(line);
            csvRows.add(tokens);
        }
        return csvRows;
    }

    static List<BatRecord> getBatRecords(List<List<String>> csvRows) throws Exception {
        List<BatRecord> rows = new ArrayList<>();
        for (List<String> row : csvRows) {
            BatRecord br = new BatRecord();
            br.setDataSeqID(   parseInt(row.get(0)));
            br.setDataEntry(   parseInt(row.get(1)));
            br.setCaveDataSer( parseInt(row.get(2)));
            br.setBioGeoRealm( row.get(3));
            br.setContinent(   row.get(4));
            br.setBiomeClas(   row.get(5));
            br.setCountryRec(  row.get(6));
            br.setCaveSite(    row.get(7));
            br.setLatitude(    Double.parseDouble(row.get(8)));
            br.setLongitude(   Double.parseDouble(row.get(9)));
            br.setSpeciesName( row.get(10));
            rows.add(br);
        }
        return rows;
    }

    // determines max str per col and writes to raf
    static void saveLengths(List<List<String>> csvRows, RandomAccessFile raf) throws Exception {
        int[] lens = new int[11];
        // determine longest string per column
        for (List<String> tokens : csvRows) {
            for (int i = 0; i < tokens.size(); i++) {
                int lenThis = tokens.get(i).length();
                int lenLens = lens[i];
                int max = ((lenThis > lenLens) ? lenThis : lenLens);
                lens[i] = max;
            }
        }
        // save to bin file
        raf.seek(raf.length());
        for (int len : lens) {
            raf.writeInt(len);
        }
    }

    // extracts first int from string
    static Integer parseInt(String s) {
        Matcher m = Pattern.compile("-?\\d+").matcher(s);
        return m.find() ? Integer.parseInt(m.group()) : null;
    }

    // parses csv line as list of tokens
    static List<String> parse(String s) {
        List<String> tokens = new ArrayList<>();

        // split on all commas not encased in quotes
        String regex = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";
        String[] parts = s.split(regex);

        for (String part : parts) {
            // if encased in quotes, remove them
            if (part.startsWith("\"") && part.endsWith("\"")) {
                part = part.substring(1, part.length() - 1);
            }
            tokens.add(part.trim());
        }
        return tokens;
    }

}