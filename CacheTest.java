import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CacheTest {

    @Test
    public void testSum1to100() {
        String[] program = {
                "copy 100 r1",   // Word 0, Top half
                "copy 0 r2",     // Word 0, Bottom half

                "copy 0 r3",     // Word 1, Top half
                "copy r0 r0",    // Word 1, Bottom half (Padding to align the loop)

                //  LOOP START (Word Address 2)
                "add 1 r2",      // Word 2, Top half (i++)
                "add r2 r3",     // Word 2, Bottom half (sum = sum + i)

                "compare r1 r2", // Word 3, Top half (compare 100 to i)
                "bne -1",        // Word 3, Bottom half (Branch -1 goes back to Word 2)

                "syscall 0",     // Word 4, Top half (Print registers)
                "halt"           // Word 4, Bottom half
        };

        var assembled = Assembler.assemble(program);
        var merged = Assembler.finalOutput(assembled);

        var m = new Memory();
        m.load(merged);

        var p = new Processor(m);
        p.run();

        // Verify it finished and print the clock cycles!
        System.out.println("Final Clock Cycles: " + p.currentClockCycle);
    }

    @Test
    public void testArraySum() {
        String[] program = {
                "copy 200 r1",   // Word 0 Top: r1 = Base address of array
                "copy 0 r2",     // Word 0 Bot: r2 = Index (0 to 99)

                "copy 100 r3",   // Word 1 Top: r3 = Limit (100)
                "copy 0 r4",     // Word 1 Bot: r4 = Running Sum

                //  LOOP START (Word Address 2)
                "copy r1 r5",    // Word 2 Top: Temp copy of base address
                "load r2 r5",    // Word 2 Bot: r5 = mem[Base + Index]

                "add r5 r4",     // Word 3 Top: sum = sum + loaded value
                "add 1 r2",      // Word 3 Bot: index++

                "compare r3 r2", // Word 4 Top: compare 100 to index
                "bne -2",        // Word 4 Bot: branch back 2 words to Word 2

                "syscall 0",     // Word 5 Top: Print
                "halt"           // Word 5 Bot
        };

        var assembled = Assembler.assemble(program);
        var merged = Assembler.finalOutput(assembled);

        var m = new Memory();
        m.load(merged);

        // Inject mock data into memory for the array (Addresses 200 to 299)
        for (int i = 0; i < 100; i++) {
            Word32 val = new Word32();
            TestConverter.fromInt(i + 1, val); // Sum 1 to 100
            val.copy(m.readBlock(200 + (i - (i % 8)))[i % 8]);
        }

        var p = new Processor(m);
        p.run();

        System.out.println("Array Test Final Clock Cycles: " + p.currentClockCycle);
    }


    @Test
    public void testLinkedListSum() {
        String[] program = {
                "copy 300 r1",   // Word 0 Top: r1 = Current Node Address
                "copy 0 r2",     // Word 0 Bot: r2 = Running Sum

                "copy 0 r3",     // Word 1 Top: r3 = Null Pointer (0)
                "copy r0 r0",    // Word 1 Bot: Padding

                //  LOOP START (Word 2)
                "copy r1 r4",    // Word 2 Top: Temp copy of node address
                "load 0 r4",     // Word 2 Bot: r4 = mem[Address + 0] (The Value)

                "add r4 r2",     // Word 3 Top: sum = sum + value
                "copy r1 r5",    // Word 3 Bot: Temp copy of node address again

                "load 1 r5",     // Word 4 Top: r5 = mem[Address + 1] (The Next Address)
                "copy r5 r1",    // Word 4 Bot: Current Node = Next Address

                "compare r3 r1", // Word 5 Top: Is Current Node == 0?
                "bne -5",        // Word 5 Bot: Branch back 5 words to Word 2

                "syscall 0",     // Word 6 Top: Print
                "halt"           // Word 6 Bot
        };

        var assembled = Assembler.assemble(program);
        var merged = Assembler.finalOutput(assembled);

        var m = new Memory();
        m.load(merged);

        // Inject mock data for Linked List (Node at 300 -> 302 -> 304 ...)

        var p = new Processor(m);
        p.run();

        System.out.println("Linked List Final Clock Cycles: " + p.currentClockCycle);
    }
}