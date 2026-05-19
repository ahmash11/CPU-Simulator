public class Memory {
    public Word32 address= new Word32();
    public Word32 value = new Word32();

    private final Word32[] dram= new Word32[1000];

    public int addressAsInt() {
        long result = 0; // Use long to prevent sign extension issues on 32-bit unsigned math
        Bit temp = new Bit(false);

        // Loop from Index 0 (MSB) to Index 31 (LSB)
        for (int i = 0; i < 32; i++) {
            address.getBitN(i, temp);
            if (temp.getValue()) {
                result += (1L << (31 - i));
            }
        }

        // The range is strictly 0-999 per the assignment instructions.
        if (result < 0 || result > 999) {
            throw new IndexOutOfBoundsException("Memory address out of bounds: " + result);
        }

        return (int) result;
    }

    public Memory() {
        // Initialize all memory blocks to avoid NullPointerExceptions
        for (int i = 0; i < 1000; i++) {
            dram[i] = new Word32();
        }
    }


    public void read() {
        // Copy the data from the dram array at 'address' into 'value'
        dram[addressAsInt()].copy(value);
    }

    public void write() {
        // Copy the data from 'value' into the dram array at 'address'
        value.copy(dram[addressAsInt()]);
    }

    public void load(String[] data) {
        // The first string is written to address 0, then next to address 1, etc.
        for (int i = 0; i < data.length; i++) {
            if (data[i].length() != 32) {
                throw new IllegalArgumentException("String length must be 32 characters.");
            }
            if (i >= 1000) {
                throw new IndexOutOfBoundsException("Program size exceeds memory capacity.");
            }

            Word32 word = new Word32();
            for (int j = 0; j < 32; j++) {
                char c = data[i].charAt(j);
                if (c == '1') {
                    word.setBitN(j, new Bit(true));
                } else if (c == '0') {
                    word.setBitN(j, new Bit(false));
                } else {
                    throw new IllegalArgumentException("Invalid binary character found: " + c);
                }
            }

            // Store the completely built word into memory
            word.copy(dram[i]);
        }
    }

    //added for assignment 6: Cache

    public Word32[] readBlock(int startAddress) {
        Word32[] block = new Word32[8];
        for (int i = 0; i < 8; i++) {
            block[i] = new Word32();
            // Prevent out-of-bounds if a block is requested near the very end of memory
            if (startAddress + i < 1000) {
                dram[startAddress + i].copy(block[i]);
            }
        }
        return block;
    }

    public void writeBlock(int startAddress, Word32[] block) {
        for (int i = 0; i < 8; i++) {
            if (startAddress + i < 1000) {
                block[i].copy(dram[startAddress + i]);
            }
        }
    }
}