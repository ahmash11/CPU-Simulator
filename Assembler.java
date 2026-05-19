import java.util.HashMap;
import java.util.LinkedList;

public class Assembler {

    // Map string commands directly to their integer opcodes
    private static final HashMap<String, Integer> opcodes = new HashMap<>();

    static {
        opcodes.put("halt", 0);
        opcodes.put("add", 1);
        opcodes.put("and", 2);
        opcodes.put("multiply", 3);
        opcodes.put("leftshift", 4);
        opcodes.put("subtract", 5);
        opcodes.put("or", 6);
        opcodes.put("rightshift", 7);
        opcodes.put("syscall", 8);
        opcodes.put("call", 9);
        opcodes.put("return", 10);
        opcodes.put("compare", 11);
        opcodes.put("ble", 12);
        opcodes.put("blt", 13);
        opcodes.put("bge", 14);
        opcodes.put("bgt", 15);
        opcodes.put("beq", 16);
        opcodes.put("bne", 17);
        opcodes.put("load", 18);
        opcodes.put("store", 19);
        opcodes.put("copy", 20);
    }

    public static String[] assemble(String[] input) {
        String[] result = new String[input.length];

        for (int i = 0; i < input.length; i++) {
            // Clean up the string to handle extra spaces
            String line = input[i].trim().replaceAll("\\s+", " ");
            String[] parts = line.split(" ");

            String command = parts[0].toLowerCase();
            int opcodeNum = opcodes.get(command);
            String opcodeBin = toBinary(opcodeNum, 5);

            // 1. Call/Return/Branch format (Opcode + 11-bit Immediate)
            if (isCallReturnFormat(opcodeNum)) {
                int immediate = 0;
                if (parts.length > 1) {
                    immediate = Integer.parseInt(parts[1]);
                }
                result[i] = opcodeBin + toBinary(immediate, 11);
            }
            // 2. 2R or Immediate format
            else {
                // Determine format based on whether the first parameter is a register (starts with 'r') or an immediate number
                boolean isImmediate = !parts[1].toLowerCase().startsWith("r");
                String formatBit = isImmediate ? "1" : "0";

                String sourceOrImmBin;
                if (isImmediate) {
                    // Parse the immediate number
                    sourceOrImmBin = toBinary(Integer.parseInt(parts[1]), 5);
                } else {
                    // Strip the 'r' and parse the register number
                    int regNum = Integer.parseInt(parts[1].toLowerCase().substring(1));
                    sourceOrImmBin = toBinary(regNum, 5);
                }

                int destRegNum = 0;
                if (parts.length > 2) {
                    // Strip the 'r' for destination register
                    destRegNum = Integer.parseInt(parts[2].toLowerCase().substring(1));
                }
                String destBin = toBinary(destRegNum, 5);

                // Assemble: Opcode (5) + Format (1) + Source/Imm (5) + Dest (5)
                result[i] = opcodeBin + formatBit + sourceOrImmBin + destBin;
            }
        }
        return result;
    }

    public static String[] finalOutput(String[] input) {
        // Utilize the LinkedList from the skeleton import to dynamically build the output
        LinkedList<String> mergedLines = new LinkedList<>();

        for (int i = 0; i < input.length; i += 2) {
            String instruction1 = input[i];

            // If there's an odd number of instructions, pad the last one with a Halt (16 zeros)
            String instruction2 = "0000000000000000";
            if (i + 1 < input.length) {
                instruction2 = input[i + 1];
            }

            // Concatenate into a 32-bit line and add to the list
            mergedLines.add(instruction1 + instruction2);
        }

        // Convert the LinkedList back to a standard String array for the return statement
        return mergedLines.toArray(new String[0]);
    }

    // Helper method to handle two's complement binary conversion perfectly
    private static String toBinary(int value, int bits) {
        int mask = (1 << bits) - 1;
        int maskedValue = value & mask;
        String bin = Integer.toBinaryString(maskedValue);

        while (bin.length() < bits) {
            bin = "0" + bin;
        }

        if (bin.length() > bits) {
            bin = bin.substring(bin.length() - bits);
        }
        return bin;
    }

    // Helper method to categorize instructions based on the SIA
    private static boolean isCallReturnFormat(int opcode) {
        return opcode == 0 || opcode == 8 || opcode == 9 || opcode == 10 ||
                (opcode >= 12 && opcode <= 17);
    }
}