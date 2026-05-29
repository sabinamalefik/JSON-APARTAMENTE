import org.json.JSONArray;
import org.json.JSONTokener;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.stream.Collectors;

public class Main {

    public static List<Apartament> citireApartamente(String caleFisier) {
        List<Apartament> apartamente = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(caleFisier))) {
            apartamente = br.lines()
                    .map(linie -> {
                        String[] valori = linie.split(",");
                        int nrApartament = Integer.parseInt(valori[0]);
                        int suprafata = Integer.parseInt(valori[1]);
                        int nrPersoane = Integer.parseInt(valori[2]);

                        return new Apartament(nrApartament, suprafata, nrPersoane);
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
        }

        return apartamente;
    }

    public static List<Factura> citireFacturi(String caleFisier) {
        List<Factura> facturi = new ArrayList<>();

        try (FileReader fr = new FileReader(caleFisier)) {
            JSONTokener tokener = new JSONTokener(fr);
            JSONArray array = new JSONArray(tokener);

            for (int i = 0; i < array.length(); i++) {
                var obiect = array.getJSONObject(i);

                String denumire = obiect.getString("denumire");
                String repartizare = obiect.getString("repartizare");
                int valoare = obiect.getInt("valoare");

                facturi.add(new Factura(denumire, repartizare, valoare));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return facturi;
    }

    public static void main(String[] args) {
        String caleApartamente = "src/main/resources/intretinere_apartamente.txt";
        String caleFacturi = "src/main/resources/intretinere_facturi.json";
        String caleOutput = "src/main/resources/fisier.txt";

        List<Apartament> apartamente = citireApartamente(caleApartamente);
        List<Factura> facturi = citireFacturi(caleFacturi);

        System.out.println("Apartamente citite:");
        apartamente.forEach(System.out::println);

        System.out.println("\nFacturi citite:");
        facturi.forEach(System.out::println);

        System.out.println("\n---------------- CERINTA 1 ----------------");
        Apartament apartamentMaxim = apartamente.stream()
                .max(Comparator.comparingInt(Apartament::getSuprafata))
                .orElse(null);

        System.out.println("Apartamentul cu suprafata maxima:");
        System.out.println(apartamentMaxim);

        System.out.println("\n---------------- CERINTA 2 ----------------");
        int totalPersoane = apartamente.stream()
                .mapToInt(Apartament::getNrPersoane)
                .sum();

        System.out.println("Numar total persoane: " + totalPersoane);

        System.out.println("\n---------------- CERINTA 3 ----------------");
        Map<String, Integer> totalPeRepartizare = facturi.stream()
                .collect(Collectors.groupingBy(
                        Factura::getRepartizare,
                        Collectors.summingInt(Factura::getValoare)
                ));

        totalPeRepartizare.forEach((repartizare, suma) ->
                System.out.println(repartizare + " -> " + suma)
        );

        System.out.println("\n---------------- CERINTA 4 ----------------");

        int sumaSuprafata = totalPeRepartizare.getOrDefault("suprafata", 0);
        int sumaPersoana = totalPeRepartizare.getOrDefault("persoana", 0);

        try (PrintWriter pw = new PrintWriter(caleOutput)) {
            apartamente.stream()
                    .sorted(Comparator.comparingInt(Apartament::getNrApartament))
                    .forEach(ap -> {
                        int plataSuprafata = sumaSuprafata * ap.getSuprafata();
                        int plataPersoane = sumaPersoana * ap.getNrPersoane();
                        int total = plataSuprafata + plataPersoane;

                        pw.println(
                                ap.getNrApartament() + " " +
                                        ap.getSuprafata() + " " +
                                        ap.getNrPersoane() + " " +
                                        plataSuprafata + " " +
                                        plataPersoane + " " +
                                        total
                        );
                    });

            System.out.println("Fisierul a fost creat: " + caleOutput);
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("\n---------------- CERINTA 5 ----------------");

        Thread server = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(8080)) {
                System.out.println("[SERVER] Asteapta clientul...");

                try (Socket socket = serverSocket.accept()) {
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream())
                    );

                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                    int nrApartament = Integer.parseInt(in.readLine());

                    int suprafata = apartamente.stream()
                            .filter(ap -> ap.getNrApartament() == nrApartament)
                            .findFirst()
                            .map(Apartament::getSuprafata)
                            .orElse(-1);

                    out.println(suprafata);
                    System.out.println("[SERVER] Am trimis suprafata: " + suprafata);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        Thread client = new Thread(() -> {
            try {
                Thread.sleep(500);

                try (Socket socket = new Socket("localhost", 8080)) {
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream())
                    );

                    int nrApartamentTrimis = 1;
                    out.println(nrApartamentTrimis);

                    int suprafataPrimita = Integer.parseInt(in.readLine());

                    System.out.println("[CLIENT] Pentru apartamentul " +
                            nrApartamentTrimis + ", suprafata este " + suprafataPrimita);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        server.start();
        client.start();
    }
}