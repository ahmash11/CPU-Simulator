public class L2 {
    private Memory mem;
    private CacheLine[] lines = new CacheLine[4];
    private int evictIndex = 0; // Tracks which line to evict next (Round-Robin)

    public Word32 address = new Word32();
    public Word32 value = new Word32();
    public int cycleCost = 0; // Exposes latency for the Processor to read

    public L2(Memory m) {
        this.mem = m;
        for (int i = 0; i < 4; i++) {
            lines[i] = new CacheLine();
        }
    }

    public void read() {
        int addrInt = TestConverter.toInt(address);
        int baseAddress = addrInt - (addrInt % 8); // Align to the 8-word block
        int offset = addrInt % 8;

        // 1. Check L2 Hit
        for (CacheLine line : lines) {
            if (line.baseAddress == baseAddress) {
                line.data[offset].copy(value);
                cycleCost = 20; // L2 Hit Cost
                return;
            }
        }

        // 2. L2 Miss -> Fetch from Main Memory
        cycleCost = 360; // 20 (check L2) + 340 (fetch from RAM)
        Word32[] fetchedBlock = mem.readBlock(baseAddress);

        // 3. Evict old line, load new block
        CacheLine replaceLine = lines[evictIndex];
        replaceLine.baseAddress = baseAddress;
        for (int i = 0; i < 8; i++) {
            fetchedBlock[i].copy(replaceLine.data[i]);
        }

        // Update round-robin pointer
        evictIndex = (evictIndex + 1) % 4;

        // 4. Return requested value
        replaceLine.data[offset].copy(value);
    }

    public void write() {
        int addrInt = TestConverter.toInt(address);
        int baseAddress = addrInt - (addrInt % 8);
        int offset = addrInt % 8;

        boolean hit = false;

        // Write to L2 if it's currently in cache
        for (CacheLine line : lines) {
            if (line.baseAddress == baseAddress) {
                value.copy(line.data[offset]);
                hit = true;
                break;
            }
        }

        cycleCost = hit ? 20 : 360;

        // Write-through to Main Memory
        address.copy(mem.address);
        value.copy(mem.value);
        mem.write();
    }

    // Helper method used by InstructionCache to pull a full block
    public Word32[] readBlock(int baseAddress) {
        TestConverter.fromInt(baseAddress, address);
        read(); // Trigger standard read to ensure block is loaded into L2 and cycleCost updates

        for (CacheLine line : lines) {
            if (line.baseAddress == baseAddress) {
                return line.data;
            }
        }
        return null; // Should theoretically never be reached
    }
}