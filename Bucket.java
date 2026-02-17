import java.util.*;
import java.io.*;

/**
 * File: Bucket.java
 * Author: Gabe Venegas
 * Dep: RandomAccessFile
 * 
 * Persistent bucket which acts as the basic unit/block of
 * the linear hash table. Stores a group of upto MAXCOUNT
 * elements whom all hash (via primary_key / hashCode) to 
 * this same bucket, among the array of buckets held in 
 * the linear hash table binary.
 */
public class Bucket extends LinkedHashMap<Integer, Long> implements Entity {

    public static final int MAXCOUNT = 30;
    public static final int BYTES = Integer.BYTES + (MAXCOUNT * (Integer.BYTES + Long.BYTES));
    private long location = -1;

    public Bucket() {}

    public Bucket(RandomAccessFile lhl, long location) throws IOException {
        lhl.seek(location);
        this.read(lhl);
    }

    // reads from filepointer if not assigned an address, 
    // else reads again from assigned address in lhl
    public void read(RandomAccessFile lhl) throws IOException {
        this.location = (location == -1) ? lhl.getFilePointer() : location;
        lhl.seek(location);
        this.clear();
        int size = lhl.readInt();
        for (int i = 0; i < size; i++)
            this.put(lhl.readInt(), lhl.readLong());
        // skip over dead space
        lhl.skipBytes((MAXCOUNT - size) * (Integer.BYTES + Long.BYTES));
    }

    // writes to filepointer if not assigned an address, 
    // else writes again to assigned address in lhl
    public void write(RandomAccessFile lhl) throws IOException {
        this.location = (location == -1) ? lhl.getFilePointer() : location;
        lhl.seek(location);
        lhl.writeInt(this.size());
        for (Map.Entry<Integer, Long> e : this.entrySet()) {
            lhl.writeInt(e.getKey());
            lhl.writeLong(e.getValue());
        }
        // pad rest of block with zeroes
        for (int i = this.size(); i < MAXCOUNT; i++) {
            lhl.writeInt(0);
            lhl.writeLong(0L);
        }
    }
}
