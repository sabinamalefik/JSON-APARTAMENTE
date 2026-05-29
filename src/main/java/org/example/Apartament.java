public class Apartament {
    private int nrApartament;
    private int suprafata;
    private int nrPersoane;

    public Apartament(int nrApartament, int suprafata, int nrPersoane) {
        this.nrApartament = nrApartament;
        this.suprafata = suprafata;
        this.nrPersoane = nrPersoane;
    }

    public int getNrApartament() {
        return nrApartament;
    }

    public int getSuprafata() {
        return suprafata;
    }

    public int getNrPersoane() {
        return nrPersoane;
    }

    @Override
    public String toString() {
        return "Apartament{" +
                "nrApartament=" + nrApartament +
                ", suprafata=" + suprafata +
                ", nrPersoane=" + nrPersoane +
                '}';
    }
}