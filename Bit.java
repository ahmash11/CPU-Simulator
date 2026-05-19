public class Bit {


    //storage variable
    private boolean value;

    //constructor
    public Bit(boolean value) {
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }

    //setter method
    public void assign(boolean value) {
            this.value = value;
        }

    // instance version calls static version
    public void and(Bit b2, Bit result) {

        and(this, b2, result);
    }

    //logic to not use &&
    public static void and(Bit b1, Bit b2, Bit result) {
        if (b1.value) {
            if (b2.value) {
                // If b1 is true, then b2 is also  true, result is true
                result.value = true;
            } else {
                result.value = false;
            }
        } else {
            // if b1 is false, the result is always false
            result.value = false;
        }
    }

    public void or(Bit b2, Bit result) {
        or(this, b2, result);
    }

    public static void or(Bit b1, Bit b2, Bit result) {
        if (b1.value) {
            result.value = true; // if 1st is true then OR is satisfied
        } else if (b2.value) {
            result.value = true; // if 2nd is true then OR is satisfied
        } else {
            result.value = false; //if both are false then OR isn't satisfied
        }
    }

    public void xor(Bit b2, Bit result) {
        xor(this, b2, result);
    }

    public static void xor(Bit b1, Bit b2, Bit result) {
        //both has to be different
        if (b1.value) {
            if (b2.value) {
                result.value = false;
            }
            else {
                result.value = true; }

        } else
            if (b2.value) {
            result.value = true;
        }
            else  {
            result.value = false;
            }

    }

    public static void not(Bit b2, Bit result) {
        //invert the vallue
        if (b2.value) {
            result.value = false;
        } else {
            result.value = true;
        }
    }

    public void not(Bit result) {
        not(this, result);
    }

    public String toString() {
        if (this.value) {
        return "1";
        }
        else {
            return "0";
        }
    }
}
