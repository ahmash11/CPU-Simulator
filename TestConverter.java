public class TestConverter {
    public static void fromInt(int value, Word32 result) {
       Bit t= new Bit(true);
       Bit f= new Bit(false);
        // Loop from Index 0 (MSB) to Index 31 (LSB)
        for (int i = 0; i < 32; i++) {
            // We want to check the bit at position 'i' in the Word32.
            // In Word32, index 31 is the 1s place (2^0).
            // In Java int, bit 0 is the 1s place.
            // So we shift the number 1 to the left by (31 - i) spots.
            int mask = 1 << (31 - i);

            // If (value AND mask) is not zero, that bit is 1.
            if ((value & mask) != 0) {
                result.setBitN(i, t);
            } else {
                result.setBitN(i, f);
            }
        }
    }

    public static int toInt(Word32 value) {
        int result = 0;
        Bit temp = new Bit(false);

        // Loop through all 32 bits
        for (int i = 0; i < 32; i++) {
            value.getBitN(i, temp);

            if (temp.getValue()) {
                // If the bit is 1, we add its value to our result.
                // The value of the bit at index i is 2^(31 - i).
                // We use bitwise OR to turn that bit on in our integer.
                int mask = 1 << (31 - i);
                result = result | mask;
            }
        }
        return result;
    }
}