package conwaysGame;

public enum CellProperties{
    ALIVE((byte)(1 << 0)),
    WALL((byte)(1 << 1)),
    RES1((byte)(1 << 2)),
    RES2((byte)(1 << 3)),
    BLACK((byte)(1 << 4)),
    BLUE((byte)(1 << 5)),
    RED((byte)(1 << 6)),
    GREEN((byte)(1 << 7));

    private byte value;

    private CellProperties(byte value){
        this.value = value;
    }

    public byte getValue(){
        return value;
    }
}