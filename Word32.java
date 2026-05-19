public class Word32 {

    private Bit[] bits = new Bit[32];

    public Word32() {
        for (int i = 0; i < 32; i++) {
            bits[i] = new Bit(false);
        }
    }

    public Word32(Bit[] in) {
        for (int i = 0; i < 32; i++) {
            bits[i] = new Bit(in[i].getValue());
        }
    }

    public void getTopHalf(Word16 result) { // sets result = bits 0-15 of this word. use bit.assign
        for (int i = 0; i < 16; i++) {
            // Read bit i from Word32, write to bit i in Word16
            result.setBitN(i, this.bits[i]);
        }
    }

    public void getBottomHalf(Word16 result) { // sets result = bits 16-31 of this word. use bit.assign
        for (int i = 0; i < 16; i++) {
            // Read bit i+16 from Word32, write to bit i in Word16
            result.setBitN(i, this.bits[i + 16]);
        }
    }

    public void copy(Word32 result) { // sets result's bit to be the same as this. use bit.assign
        for (int i = 0; i < 32; i++) {
            result.bits[i].assign(this.bits[i].getValue());
        }
    }

    public boolean equals(Word32 other) {
        return equals(this, other);
    }

    public static boolean equals(Word32 a, Word32 b) {
        for (int i = 0; i < 32; i++) {
            if (a.bits[i].getValue() != b.bits[i].getValue()) {
                return false;
            }
        }
        return true;
    }

    public void getBitN(int n, Bit result) { // use bit.assign
        result.assign(bits[n].getValue());
    }

    public void setBitN(int n, Bit source) { //  use bit.assign
        bits[n].assign(source.getValue());
    }

    public void and(Word32 other, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.and(this.bits[i], other.bits[i], result.bits[i]);
        }
    }

    public static void and(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.and(a.bits[i], b.bits[i], result.bits[i]);
        }
    }

    public void or(Word32 other, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.or(this.bits[i], other.bits[i], result.bits[i]);
        }
    }

    public static void or(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.or(a.bits[i], b.bits[i], result.bits[i]);
        }
    }

    public void xor(Word32 other, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.xor(this.bits[i], other.bits[i], result.bits[i]);
        }
    }

    public static void xor(Word32 a, Word32 b, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.xor(a.bits[i], b.bits[i], result.bits[i]);
        }
    }

    public void not( Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.not(this.bits[i], result.bits[i]);
        }
    }

    public static void not(Word32 a, Word32 result) {
        for (int i = 0; i < 32; i++) {
            Bit.not(a.bits[i], result.bits[i]);
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Bit bit : bits) {
            sb.append(bit.toString());
            sb.append(",");
        }

        return sb.toString();
    }
}
