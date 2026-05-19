public class Shifter {

    public static void LeftShift(Word32 source, int amount, Word32 result) {
        // Limit shift to lowest 5 bits (0-31)
        int shift = amount & 0b11111;

        Bit tempBit = new Bit(false);
        Bit zeroBit = new Bit(false); // To fill in gaps

        for (int i = 0; i < 32; i++) {
            // For Left Shift, we grab the bit that is 'shift' spots to the right. e.g., at index 0, we want the bit from index 0 + shift
            int sourceIndex = i + shift;

            if (sourceIndex < 32) {
                source.getBitN(sourceIndex, tempBit);
                result.setBitN(i, tempBit);
            } else {
                // If it goes off the end, fill with 0
                result.setBitN(i, zeroBit);
            }
        }
    }

    public static void RightShift(Word32 source, int amount, Word32 result) {
        // Limit shift to lowest 5 bits
        int shift = amount & 0b11111;

        Bit tempBit = new Bit(false);
        Bit zeroBit = new Bit(false);

        for (int i = 0; i < 32; i++) {
            // For Right Shift, we grab the bit that is 'shift' spots to the left. e.g., at index 31, we want the bit from index 31 - shift
            int sourceIndex = i - shift;

            if (sourceIndex >= 0) {
                source.getBitN(sourceIndex, tempBit);
                result.setBitN(i, tempBit);
            } else {
                // If it goes off the start, fill with 0
                result.setBitN(i, zeroBit);
            }
        }
    }
}