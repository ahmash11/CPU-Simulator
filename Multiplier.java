public class Multiplier {
    public static void multiply(Word32 a, Word32 b, Word32 result) {
        // 1. Initialize result to 0 (Word32 constructor does this by default), to be safe, copy a blank word into it or assume caller passed clean result.
        //  will accumulate into a new temp word first to avoid overwriting inputs if result==a
        Word32 accumulation = new Word32();
        Word32 shiftedA = new Word32();
        Bit bBit = new Bit(false);

        // Loop through every bit of the multiplier (b)
        // iterate from LSB (31) to MSB (0)
        for (int i = 31; i >= 0; i--) {
            b.getBitN(i, bBit);

            // If the current bit of B is 1
            if (bBit.getValue()) {
                // Calculate shift amount.
                // Index 31 is shift 0. Index 30 is shift 1.
                // shift = 31 - i
                int shiftAmount = 31 - i;

                // Shift A to the left by the calculated amount
                Shifter.LeftShift(a, shiftAmount, shiftedA);

                // Add the shifted A to our accumulation
                // We must use a separate temp variable for the add result
                // because we need the old accumulation value as input.
                Word32 tempSum = new Word32();
                Adder.add(accumulation, shiftedA, tempSum);

                // Update accumulation
                tempSum.copy(accumulation);
            }
        }

        // Copy final answer to result
        accumulation.copy(result);
    }
}