package dsa;

import java.util.*;

public class SuccinctBitVector {

    private final int size;
    private final long[] bits;
    private final int[] rankCache;

    public SuccinctBitVector(int size) {
        this.size = size;
        this.bits = new long[(size + 63) / 64];
        this.rankCache = new int[this.bits.length + 1];
    }

    public void set(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        bits[index / 64] |= 1L << (index % 64);
        rebuildCache();
    }

    public boolean get(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        return ((bits[index / 64] >>> (index % 64)) & 1L) != 0;
    }

    public int rank(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        int block = index / 64;
        int r = rankCache[block];
        long mask = (index % 64) == 63 ? -1L : ((1L << ((index % 64) + 1)) - 1);
        r += Long.bitCount(bits[block] & mask);
        return r;
    }

    public int select(int count) {
        if (count <= 0 || count > rank(size - 1)) return -1;
        int low = 0, high = bits.length - 1;
        while (low < high) {
            int mid = (low + high) / 2;
            if (rankCache[mid + 1] < count) low = mid + 1; else high = mid;
        }
        int baseRank = rankCache[low];
        long block = bits[low];
        for (int i = 0; i < 64; i++) {
            if ((block & (1L << i)) != 0) {
                baseRank++;
                if (baseRank == count) return low * 64 + i;
            }
        }
        return -1;
    }

    public int select0(int count) {
        int target = count;
        int t = 0;

        for (int i = 0; i < size; i++) {
            if (!get(i)) t++;
            if (t == target) return i;
        }
        return -1;
    }

    private void rebuildCache() {
        int sum = 0;
        rankCache[0] = 0;
        for (int i = 0; i < bits.length; i++) {
            sum += Long.bitCount(bits[i]);
            rankCache[i + 1] = sum;
        }
    }
}
