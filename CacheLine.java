public class CacheLine {
    public int baseAddress = -1; // -1 indicates an empty/invalid cache line
    public Word32[] data = new Word32[8];

    public CacheLine() {
        for (int i = 0; i < 8; i++) {
            data[i] = new Word32();
        }
    }
}