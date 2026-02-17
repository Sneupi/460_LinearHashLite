import java.util.*;
import java.io.*;

/**
 * File: LHL.java
 * Author: Gabe Venegas
 * Dep: RandomAccessFile
 * 
 * Java class that maintains a simplified version of a linear hash
 * table & algorithm (thus "Linear Hash Lite"). The table itself is
 * stored within a binary file, and when navigated allows a set of 
 * records (contained within a complementary binary index file) to
 * be quickly found and accessed by primary_key / hashCode. 
 * 
 * The Linear Hash Lite binary file is arranged as follows:
 * | Bucket_0 | ... | Bucket_N | EOF
 * 
 * where N = 2^(H+1), meaning we can find the index of the bucket 
 * assigned to holding the pointer of any arbitrary record as:
 * bucket_index = record_primary_key % 2^(H+1)
 * 
 * If the bucket holds a pointer to the desired bucket, then success,
 * else (for a whole & proper LHL) it is not to be found.
 * 
 * For indexing of new elements to the LHL, if there exists space in 
 * the right bucket to add the new element, we may simply insert it. 
 * Otherwise, we must expand the hash table by a factor of 2, and 
 * re-hash each key to then redistribute to their new proper buckets.
 * This operation guarantees that each bucket prior to expansion is
 * at least half-full, meaning we have room to index our new element. 
 */
public class LHL {

    private RandomAccessFile lhl;

    public LHL(RandomAccessFile lhl) throws IOException {
        this.lhl = lhl;
        if (lhl.length() == 0) {
            (new Bucket()).write(lhl);
            (new Bucket()).write(lhl);
        }
    }

    // puts record key and it's (binary index file) address into LHL binary
    public void put(Integer hashKey, Long recordAddr) throws IOException {
        Bucket bucket = getBucketByHashKey(lhl, hashKey);
        
        if (bucket.size() >= Bucket.MAXCOUNT) {
            upsize();
            bucket = getBucketByHashKey(lhl, hashKey);
        }
        bucket.put(hashKey, recordAddr);
        bucket.write(lhl);
    }

    // get location of record if its key is indexed in LHL binary, else null
    public Long get(Integer hashKey) throws IOException {
        Bucket b = getBucketByHashKey(lhl, hashKey);
        return b.get(hashKey);
    }
    

    // ========================================================================
    // Utility
    // ========================================================================


    public static int h(Object o, int h) throws IOException {
        return Math.abs(o.hashCode()) % (int) Math.pow(2, h + 1);
    }

    public static int getBucketCount(RandomAccessFile raf) throws IOException {
        return (int)raf.length() / Bucket.BYTES;
    }

    public static int getH(RandomAccessFile raf) throws IOException {
        //log2(bucketCount) - 1
        return (31 - Integer.numberOfLeadingZeros(getBucketCount(raf))) - 1; 
    }

    
    // ========================================================================
    // Helpers
    // ========================================================================

    private Bucket getBucketByHashKey(RandomAccessFile lhl, Integer hashKey) throws IOException {
        int idx = LHL.h(hashKey, LHL.getH(lhl));
        return new Bucket(lhl, (idx * Bucket.BYTES));
    }

    private void upsize() throws IOException {
        int oldCount = getBucketCount(lhl); // before write
        // double the bucket count
        lhl.seek(lhl.length());
        for (int i = 0; i < oldCount; i++)
            (new Bucket()).write(lhl);
        
        // iterate buckets, moving elements if its index changed
        for (int i = 0; i < oldCount; i++) {
            Bucket oldB = new Bucket(lhl, (long)(Bucket.BYTES * i));
            Bucket newB = new Bucket(lhl, (long)(Bucket.BYTES * (i + oldCount)));
            // for each elem of bucket, calc its new hash index
            for (Map.Entry<Integer, Long> rec : new HashMap<>(oldB).entrySet()) {
                int rKey = rec.getKey();
                long rPtr = rec.getValue();
                int oldIdx = h(rKey, getH(lhl) - 1);
                int newIdx = h(rKey, getH(lhl));
                // element hashes to new bucket, so move it 
                if (oldIdx != newIdx) {
                    oldB.remove(rKey);
                    newB.put(rKey, rPtr);
                }
            }
            oldB.write(lhl);
            newB.write(lhl);
        }
    }

}
