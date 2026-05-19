public class Adder {
    public static void subtract(Word32 a, Word32 b, Word32 result) {

        Word32 invertedB = new Word32();
        Word32 negativeB = new Word32();
        Word32 one = new Word32();

        // Invert B (~B)
        b.not(invertedB);

        // Create the number 1 (using TestConverter)
        Bit onBit = new Bit(true);
        one.setBitN(31, onBit); // Index 31 is the 1s place (LSB)

        // 3. Add 1 to invertedB to get Two's Complement (-B)
        add(invertedB, one, negativeB);

        // 4. Add A + (-B)
        add(a, negativeB, result);
    }


    public static void add(Word32 a, Word32 b, Word32 result) {
        Bit carry = new Bit(false);// carry is initially 0

        Bit aBit = new Bit(false);
        Bit bBit = new Bit(false);
        Bit sum1 = new Bit(false);
        Bit sum2 = new Bit(false);
        Bit and1 = new Bit(false);
        Bit and2 = new Bit(false);
        Bit orResult = new Bit(false);

// Loop from LSB (31) to MSB (0) - Ripple Carry
        for (int i = 31; i >= 0; i--) {
            // 1. Get bits at current position
            a.getBitN(i, aBit);
            b.getBitN(i, bBit);

            // 2. Calculate Sum: A XOR B XOR Carry
            aBit.xor(bBit, sum1);     // sum1 = A XOR B
            sum1.xor(carry, sum2);    // sum2 = (A XOR B) XOR Carry

            // 3. Write Sum to result
            result.setBitN(i, sum2);

            // 4. Calculate New Carry: (A AND B) OR ((A XOR B) AND Carry)
            aBit.and(bBit, and1);     // and1 = A AND B
            sum1.and(carry, and2);    // and2 = (A XOR B) AND Carry (reusing sum1 which is A XOR B)
            and1.or(and2, orResult);  // orResult = and1 OR and2

            // Update carry for next iteration
            carry.assign(orResult.getValue());
        }
    }
}



