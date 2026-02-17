import java.util.*;
import java.io.*;

/**
 * File:   BatRecord.java
 * Author: Gabe Venegas
 * Dep:    RandomAccessFile
 * 
 * POJO that mirrors the structure of rows contained 
 * within "Dataset2.csv" (and derived binary index file)
 * on cave bat data. Implements Entity interface 
 * to persist records (and metadata) between file and Java.  
 */
public class BatRecord {
       
    private int dataSeqID;
    private int dataEntry;
    private int caveDataSer;
    private String bioGeoRealm;
    private String continent;
    private String biomeClas;
    private String countryRec;
    private String caveSite;
    private double latitude;
    private double longitude;
    private String speciesName;

    /**
     * For a binary index file full of records, each record column must be the same 
     * size, allowing us fast indexing of rows and columns (AKA the entire benefit 
     * of this file structure). To avoid arbitrarily large String field lengths to 
     * pad each string to within the binary file, we pad each String column to the
     * size of it's longest value. This metadata is expected to be found at the end 
     * of the binary file where these records are located. We can then fetch that 
     * information, informing records of this class how to index, load, and save 
     * themselves to the binary index file.
     * 
     * 1,one,abcd                      |1|one      |abcd               |
     * 2,two,mnopqrstuvwxyz12345  ==>  |2|two      |mnopqrstuvwxyz12345|
     * 3,threefour,efghijkl            |3|threefour|efghijkl           |
     */
    private static RandomAccessFile raf;

    private static int len_dataSeqID;
    private static int len_dataEntry;
    private static int len_caveDataSer;
    private static int len_bioGeoRealm;
    private static int len_continent;
    private static int len_biomeClas;
    private static int len_countryRec;
    private static int len_caveSite;
    private static int len_latitude;
    private static int len_longitude;
    private static int len_speciesName;

    // ========================================================================
    // Persistence
    // ========================================================================

    // pulls metadata on record column sizes within RAF,
    // to inform Java of the binary structure of records for read/write
    public static void init(RandomAccessFile file) throws IOException {
        raf = file;
        raf.seek(tableSize()); // expects |table|lengths|EOF
        len_dataSeqID =   raf.readInt();
        len_dataEntry =   raf.readInt();
        len_caveDataSer = raf.readInt();
        len_bioGeoRealm = raf.readInt();
        len_continent =   raf.readInt();
        len_biomeClas =   raf.readInt();
        len_countryRec =  raf.readInt();
        len_caveSite =    raf.readInt();
        len_latitude =    raf.readInt();
        len_longitude =   raf.readInt();
        len_speciesName = raf.readInt();
    }

    // writes object to RAF at current filepointer
    public void save() throws IOException {
        raf.writeInt(dataSeqID);
        raf.writeInt(dataEntry);
        raf.writeInt(caveDataSer);
        writeStr(bioGeoRealm, len_bioGeoRealm);
        writeStr(continent, len_continent);
        writeStr(biomeClas, len_biomeClas);
        writeStr(countryRec, len_countryRec);
        writeStr(caveSite, len_caveSite);
        raf.writeDouble(latitude);
        raf.writeDouble(longitude);
        writeStr(speciesName, len_speciesName);
    }

    // reads RAF at current filepointer as object
    public BatRecord load() throws IOException { 
        setDataSeqID(   raf.readInt());
        setDataEntry(   raf.readInt());
        setCaveDataSer( raf.readInt());
        setBioGeoRealm( readStr(len_bioGeoRealm));
        setContinent(   readStr(len_continent));
        setBiomeClas(   readStr(len_biomeClas));
        setCountryRec(  readStr(len_countryRec));
        setCaveSite(    readStr(len_caveSite));
        setLatitude(    raf.readDouble());
        setLongitude(   raf.readDouble());
        setSpeciesName( readStr(len_speciesName));
        return this;
    }

    // writes metadata on col lengths to RAF at current filepointer.
    // It's the expected convention to arrange the RAF as follows:
    // |table|lengths|EOF
    public static void saveLengths() throws IOException {
        raf.writeInt(len_dataSeqID);
        raf.writeInt(len_dataEntry);
        raf.writeInt(len_caveDataSer);
        raf.writeInt(len_bioGeoRealm);
        raf.writeInt(len_continent);
        raf.writeInt(len_biomeClas);
        raf.writeInt(len_countryRec);
        raf.writeInt(len_caveSite);
        raf.writeInt(len_latitude);
        raf.writeInt(len_longitude);
        raf.writeInt(len_speciesName);
    }

    // ========================================================================
    // Getters
    // ========================================================================

    public int    getDataSeqID()   { return dataSeqID; }
    public int    getDataEntry()   { return dataEntry; }
    public int    getCaveDataSer() { return caveDataSer; }
    public String getBioGeoRealm() { return bioGeoRealm; }
    public String getContinent()   { return continent; }
    public String getBiomeClas()   { return biomeClas; }
    public String getCountryRec()  { return countryRec; }
    public String getCaveSite()    { return caveSite; }
    public double getLatitude()    { return latitude; }
    public double getLongitude()   { return longitude; }
    public String getSpeciesName() { return speciesName; }

    // fetch from RAF relative to filepointer as start of record
    public static int    readDataSeqID(long recStart)   throws IOException { raf.seek(recStart + locDataSeqID());   return raf.readInt(); }
    public static int    readDataEntry(long recStart)   throws IOException { raf.seek(recStart + locDataEntry());   return raf.readInt(); }
    public static int    readCaveDataSer(long recStart) throws IOException { raf.seek(recStart + locCaveDataSer()); return raf.readInt(); }
    public static String readBioGeoRealm(long recStart) throws IOException { raf.seek(recStart + locBioGeoRealm()); return readStr(len_bioGeoRealm); }
    public static String readContinent(long recStart)   throws IOException { raf.seek(recStart + locContinent());   return readStr(len_continent); }
    public static String readBiomeClas(long recStart)   throws IOException { raf.seek(recStart + locBiomeClas());   return readStr(len_biomeClas); }
    public static String readCountryRec(long recStart)  throws IOException { raf.seek(recStart + locCountryRec());  return readStr(len_countryRec); }
    public static String readCaveSite(long recStart)    throws IOException { raf.seek(recStart + locCaveSite());    return readStr(len_caveSite); }
    public static double readLatitude(long recStart)    throws IOException { raf.seek(recStart + locLatitude());    return raf.readDouble(); }
    public static double readLongitude(long recStart)   throws IOException { raf.seek(recStart + locLongitude());   return raf.readDouble(); }
    public static String readSpeciesName(long recStart) throws IOException { raf.seek(recStart + locSpeciesName()); return readStr(len_speciesName); }

    // ========================================================================
    // Setters
    // ========================================================================

    public void setDataSeqID(int v)      { dataSeqID = v; }
    public void setDataEntry(int v)      { dataEntry = v; }
    public void setCaveDataSer(int v)    { caveDataSer = v; }
    public void setBioGeoRealm(String v) { bioGeoRealm = v; }
    public void setContinent(String v)   { continent = v; }
    public void setBiomeClas(String v)   { biomeClas = v; }
    public void setCountryRec(String v)  { countryRec = v; }
    public void setCaveSite(String v)    { caveSite = v; }
    public void setLatitude(double v)    { latitude = v; }
    public void setLongitude(double v)   { longitude = v; }
    public void setSpeciesName(String v) { speciesName = v; }

    // ========================================================================
    // Misc Utility
    // ========================================================================

    // size (in bytes) of record
    public static int size()  { return locSpeciesName() + len_speciesName; }

    // size (in bytes) of table in RAF
    public static int tableSize() throws IOException { 
        int size = (int)raf.length() - 4*11;
        if (size < 0) size = 0;
        return size;
    }

    // returns # records in table in RAF
    public static int count() throws IOException { return tableSize() / size(); }

    // get byte offset (location) of fields in BatRecord byte seq
    public static int locDataSeqID()   { return 0; }
    public static int locDataEntry()   { return locDataSeqID()   + Integer.BYTES; }
    public static int locCaveDataSer() { return locDataEntry()   + Integer.BYTES; }
    public static int locBioGeoRealm() { return locCaveDataSer() + Integer.BYTES; }
    public static int locContinent()   { return locBioGeoRealm() + len_bioGeoRealm; }
    public static int locBiomeClas()   { return locContinent()   + len_continent; }
    public static int locCountryRec()  { return locBiomeClas()   + len_biomeClas; }
    public static int locCaveSite()    { return locCountryRec()  + len_countryRec; }
    public static int locLatitude()    { return locCaveSite()    + len_caveSite; }
    public static int locLongitude()   { return locLatitude()    + Double.BYTES; }
    public static int locSpeciesName() { return locLongitude()   + Double.BYTES; }

    public static List<Integer> getLengths() {
        return List.of(
            len_dataSeqID, len_dataEntry, len_caveDataSer, len_bioGeoRealm, 
            len_continent, len_biomeClas, len_countryRec, len_caveSite, 
            len_latitude, len_longitude, len_speciesName
        );
    }

    // get length (in chars) of longest string per column
    public static int getLenDataSeqID() {   return len_dataSeqID; }
    public static int getLenDataEntry() {   return len_dataEntry; }
    public static int getLenCaveDataSer() { return len_caveDataSer; }
    public static int getLenBioGeoRealm() { return len_bioGeoRealm; }
    public static int getLenContinent() {   return len_continent; }
    public static int getLenBiomeClas() {   return len_biomeClas; }
    public static int getLenCountryRec() {  return len_countryRec; }
    public static int getLenCaveSite() {    return len_caveSite; }
    public static int getLenLatitude() {    return len_latitude; }
    public static int getLenLongitude() {   return len_longitude; }
    public static int getLenSpeciesName() { return len_speciesName; }

    public String toString() {
        return String.format(
            "[%-" + len_dataSeqID + "s]" + 
            "[%-" + len_dataEntry + "s]" + 
            "[%-" + len_caveDataSer + "s]" + 
            "[%-" + len_bioGeoRealm + "s]" + 
            "[%-" + len_continent + "s]" + 
            "[%-" + len_biomeClas + "s]" + 
            "[%-" + len_countryRec + "s]" + 
            "[%-" + len_caveSite + "s]" + 
            "[%-" + len_latitude + "s]" + 
            "[%-" + len_longitude + "s]" + 
            "[%-" + len_speciesName + "s]",
            dataSeqID,
            dataEntry,
            caveDataSer,
            bioGeoRealm,
            continent,
            biomeClas,
            countryRec,
            caveSite,
            latitude,
            longitude,
            speciesName
        );
    }

    // ========================================================================
    // Helpers
    // ========================================================================

    public static void writeStr(String s, int len) throws IOException {
        StringBuffer str = new StringBuffer(s);
        str.setLength(len); // pads to right with nulls
        raf.writeBytes(str.toString());
    }

    public static String readStr(int len) throws IOException {
        byte[] str = new byte[len];
        raf.readFully(str);
        return new String(str).trim();
    }
    
}
