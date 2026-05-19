public class ALU {
    public Word16 instruction = new Word16();
    public Word32 op1 = new Word32();
    public Word32 op2 = new Word32();
    public Word32 result = new Word32();
    public Bit less = new Bit(false);
    public Bit equal = new Bit(false);

    public void doInstruction(){
        // Extract the OPCODE (first 5 bits of the instruction) 
        int opcode = 0;
        Bit temp = new Bit(false);
        for (int i = 0; i < 5; i++) {
            instruction.getBitN(i, temp);
            if (temp.getValue()) {
                opcode += (1 << (4 - i));
            }
        }

        switch (opcode) {
            case 1:  // Add 
            case 9:  // Call 
            case 12: // BLE 
            case 13: // BLT 
            case 14: // BGE 
            case 15: // BGT 
            case 16: // BEQ 
            case 17: // BNE 
            case 18: // Load (Immediate format uses addition) 
            case 19: // Store 
                // Assignment specifies branch instructions and others require addition to calculate destinations
                Adder.add(op1, op2, result);
                break;
            case 2: // And 
                op1.and(op2, result);
                break;
            case 3: // Multiply 
                Multiplier.multiply(op1, op2, result);
                break;
            case 4: // LeftShift
                Shifter.LeftShift(op1, getShiftAmount(op2), result);
                break;
            case 5: // Subtract
                Adder.subtract(op1, op2, result);
                break;
            case 6: // Or
                op1.or(op2, result);
                break;
            case 7: // RightShift
                Shifter.RightShift(op1, getShiftAmount(op2), result);
                break;
            case 11: // Compare
                // Subtract op2 from op1 to set status flags
                Adder.subtract(op1, op2, result);
                updateFlags();
                break;
            case 20: // Copy 
                op2.copy(result);
                break;
            // Opcodes like 0 (Halt) or 8 (Syscall) are typically handled by the CPU control unit, not the ALU.
        }
    }

    // Helper method to extract the lower 5 bits of op2 for shift instructions
    private int getShiftAmount(Word32 operand) {
        int amount = 0;
        Bit temp = new Bit(false);
        // Lowest 5 bits are at indices 27 to 31
        for (int i = 27; i <= 31; i++) {
            operand.getBitN(i, temp);
            if (temp.getValue()) {
                amount += (1 << (31 - i));
            }
        }
        return amount;
    }

    // Helper method to update the 'less' and 'equal' bits for Compare operations
    private void updateFlags() {
        // Check if equal (all bits of result are 0)
        boolean isZero = true;
        Bit temp = new Bit(false);
        for (int i = 0; i < 32; i++) {
            result.getBitN(i, temp);
            if (temp.getValue()) {
                isZero = false;
                break;
            }
        }
        equal.assign(isZero);

        // Check if less (if MSB is 1, the two's complement result is negative)
        result.getBitN(0, temp); // Index 0 is the Most Significant Bit
        less.assign(temp.getValue());
    }
}
