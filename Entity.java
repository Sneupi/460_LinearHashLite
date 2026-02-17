import java.io.IOException;
import java.io.RandomAccessFile;

public interface Entity {
    
    /**
     * Note: Each child should define a "public static final BYTES" as simple
     *       user convenience. 
     * 
     * Note: (depending on implementation) It may be beneficial to 
     *       internally hold the byte offset (a location field) to where 
     *       this entity instance exists in the RAF, for ease of mirroring 
     *       frequent read/write operations between Java object instance 
     *       and it's in-storage counterpart. 
     */

    public abstract void read(RandomAccessFile raf) throws IOException;
    public abstract void write(RandomAccessFile raf) throws IOException; 

}
