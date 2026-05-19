public class InstructionCache {
    private L2 l2Cache;
    private CacheLine line = new CacheLine();

    public Word32 address = new Word32();
    public Word32 value = new Word32();
    public int cycleCost = 0;

    public InstructionCache(L2 l2) {
        this.l2Cache = l2;
    }

    public void read() {
        int addrInt = TestConverter.toInt(address);
        int baseAddress = addrInt - (addrInt % 8);
        int offset = addrInt % 8;

        // 1. Check IC Hit
        if (line.baseAddress == baseAddress) {
            line.data[offset].copy(value);
            cycleCost = 10; // IC Hit Cost
            return;
        }

        // 2. IC Miss -> Fetch block from L2 Cache
        Word32[] fetchedBlock = l2Cache.readBlock(baseAddress);
        cycleCost = 10 + l2Cache.cycleCost; // 10 (check IC) + whatever L2 took (20 or 360)

        // 3. Load block into IC
        line.baseAddress = baseAddress;
        for (int i = 0; i < 8; i++) {
            fetchedBlock[i].copy(line.data[i]);
        }

        // 4. Return requested value
        line.data[offset].copy(value);
    }
}