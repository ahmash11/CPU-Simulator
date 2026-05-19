import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

public class Processor {
    private Memory mem;
    public List<String> output = new LinkedList<>();

    private Word32[] registers = new Word32[32];
    private Word32 pc = new Word32();
    private Word32 currentInstructionWord = new Word32();
    private Word16 currentInstruction = new Word16();
    private ALU alu = new ALU();
    private Stack<Word32> callStack = new Stack<>();

    // Assignment 6: Caches and Clock
    public long currentClockCycle = 0;
    private L2 l2;
    private InstructionCache ic;

    private int currentOpcode;
    private int rdIndex, rsIndex;
    private boolean isImmediateFormat;
    private Word32 op1 = new Word32();
    private Word32 op2 = new Word32();
    private boolean isHalted = false;

    // Hardware Constants
    private Word32 wordOne = new Word32();
    private Word32 evenMask = new Word32();
    private Word32 currentMemAddress = new Word32();

    public Processor(Memory m) {
        this.mem = m;
        for (int i = 0; i < 32; i++) registers[i] = new Word32();

        // Initialize Caches
        this.l2 = new L2(mem);
        this.ic = new InstructionCache(l2);

        TestConverter.fromInt(1, wordOne);
        for(int i = 0; i < 31; i++) evenMask.setBitN(i, new Bit(true));
        evenMask.setBitN(31, new Bit(false));
    }

    public void run() {
        while (!isHalted) {
            fetch();
            decode();
            execute();
            store();
        }
    }

    private void fetch() {
        // 1. Shift PC right by 1 to get Word Address (pc / 2)
        for (int i = 30; i >= 0; i--) {
            Bit b = new Bit(false);
            pc.getBitN(i, b);
            currentMemAddress.setBitN(i + 1, b);
        }
        currentMemAddress.setBitN(0, new Bit(false));

        // 2. Read from Instruction Cache instead of Memory
        currentMemAddress.copy(ic.address);
        ic.read();
        ic.value.copy(currentInstructionWord);
        currentClockCycle += ic.cycleCost; // Add IC latency

        // 3. Determine Even/Odd instruction
        Bit lsb = new Bit(false);
        pc.getBitN(31, lsb);

        if (!lsb.getValue()) {
            currentInstructionWord.getTopHalf(currentInstruction);
        } else {
            currentInstructionWord.getBottomHalf(currentInstruction);
        }
    }

    private void decode() {
        currentOpcode = 0;
        Bit bit = new Bit(false);
        for (int i = 0; i < 5; i++) {
            currentInstruction.getBitN(i, bit);
            if (bit.getValue()) currentOpcode += (1 << (4 - i));
        }
        if (currentOpcode == 0) { isHalted = true; return; }

        if (isCallReturnOrBranch(currentOpcode)) {
            // Hardware bit-level sign extension for 11-bit jump offsets directly into op1
            extractImmediateToWord(5, 11, op1);
        } else {
            currentInstruction.getBitN(5, bit);
            isImmediateFormat = bit.getValue();

            // Use unsigned extraction only for the register array indices (0-31)
            rsIndex = extractUnsigned(6, 5);
            rdIndex = extractUnsigned(11, 5);

            registers[rdIndex].copy(op1); // op1 = Destination

            if (isImmediateFormat) {
                // Hardware bit-level sign extension for 5-bit Immediate directly into op2
                extractImmediateToWord(6, 5, op2);
            } else {
                registers[rsIndex].copy(op2); // op2 = Source Reg
            }
        }
    }

    private void execute() {
        if (isHalted) return;

        switch (currentOpcode) {
            case 8: // Syscall
                int sysType = extractUnsigned(5, 11);
                if (sysType == 0) printReg();
                else if (sysType == 1) printMem();
                break;
            case 18: // Load
                if (isImmediateFormat) Adder.add(op1, op2, l2.address);
                else op2.copy(l2.address);
                l2.read(); // Go through L2 Cache
                currentClockCycle += l2.cycleCost;
                break;
            case 19: // Store
                op1.copy(l2.address);
                op2.copy(l2.value);
                l2.write(); // Go through L2 Cache
                currentClockCycle += l2.cycleCost;
                break;
            default: // ALU Math and Logic
                op1.copy(alu.op1);
                op2.copy(alu.op2);
                currentInstruction.copy(alu.instruction);
                alu.doInstruction();

                // ALU Cycle Penalties
                if (currentOpcode == 3) {
                    currentClockCycle += 10; // Multiplication costs 10
                } else if (isArithmetic(currentOpcode) || currentOpcode == 11) {
                    currentClockCycle += 2; // Other ALU functions cost 2
                }
                break;
        }
    }

    private void store() {
        if (isHalted) return;

        if ((isArithmetic(currentOpcode) && currentOpcode != 11) || currentOpcode == 18 || currentOpcode == 20) {
            if (currentOpcode == 18) l2.value.copy(registers[rdIndex]);
            else alu.result.copy(registers[rdIndex]);
        }

        Word32 nextPc = new Word32();
        Adder.add(pc, wordOne, nextPc);

        switch (currentOpcode) {
            case 9:
                Word32 returnAddr = new Word32();
                nextPc.copy(returnAddr);
                callStack.push(returnAddr);
                calculateBranchTarget();
                break;
            case 10:
                callStack.pop().copy(pc);
                break;
            default:
                if (isBranch(currentOpcode) && shouldBranch()) {
                    calculateBranchTarget();
                } else {
                    nextPc.copy(pc);
                }
                break;
        }
    }

    private void calculateBranchTarget() {
        Word32 basePc = new Word32();
        pc.and(evenMask, basePc);
        Word32 offsetTimesTwo = new Word32();
        Adder.add(op1, op1, offsetTimesTwo);
        Adder.add(basePc, offsetTimesTwo, pc);
    }

    // Hardware-level bit extraction and sign extension
    private void extractImmediateToWord(int start, int len, Word32 target) {
        Bit signBit = new Bit(false);
        currentInstruction.getBitN(start, signBit); // Get the MSB of the immediate (the sign bit)

        // 1. Sign Extension: Fill all the upper bits of the 32-bit word with the sign bit
        for (int i = 0; i < 32 - len; i++) {
            target.setBitN(i, signBit);
        }

        // 2. Copy the actual immediate bits into the lowest bits of the 32-bit word
        for (int i = 0; i < len; i++) {
            Bit b = new Bit(false);
            currentInstruction.getBitN(start + i, b);
            target.setBitN((32 - len) + i, b);
        }
    }

    // Standard unsigned extractor purely for finding Java array indices (Register 0 to 31)
    private int extractUnsigned(int start, int len) {
        int val = 0;
        Bit b = new Bit(false);
        for (int i = 0; i < len; i++) {
            currentInstruction.getBitN(start + i, b);
            if (b.getValue()) val += (1 << (len - 1 - i));
        }
        return val;
    }

    private boolean shouldBranch() {
        switch (currentOpcode) {
            case 12: return alu.less.getValue() || alu.equal.getValue();
            case 13: return alu.less.getValue();
            case 14: return !alu.less.getValue() || alu.equal.getValue();
            case 15: return !alu.less.getValue() && !alu.equal.getValue();
            case 16: return alu.equal.getValue();
            case 17: return !alu.equal.getValue();
            default: return false;
        }
    }

    private boolean isCallReturnOrBranch(int op) { return op == 9 || op == 10 || (op >= 12 && op <= 17); }
    private boolean isBranch(int op) { return op >= 12 && op <= 17; }
    private boolean isArithmetic(int op) { return (op >= 1 && op <= 7) || op == 11; }

    private void printReg() {
        for (int i = 0; i < 32; i++) output.add("r" + i + ":" + registers[i].toString());
    }

    private void printMem() {
        Word32 addr = new Word32();
        for (int i = 0; i < 1000; i++) {
            TestConverter.fromInt(i, addr);
            addr.copy(mem.address); mem.read();
            output.add(i + ":" + mem.value.toString() + "(" + TestConverter.toInt(mem.value) + ")");
        }
    }
}