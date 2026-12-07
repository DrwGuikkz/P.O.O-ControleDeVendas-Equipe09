package controlevendas;

public interface Conversor<T> {
    String paraLinha(T objeto);
    T deLinha(String linha);
}
