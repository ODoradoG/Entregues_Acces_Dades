
package EX5;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Scanner;

public class Exercici51OriolDorado {

    public static void main(String[] args) {
        Pais[] paisos = new Pais[5];

        paisos[0] = new Pais("Albània", "ALB", "Tirana");
        paisos[1] = new Pais("Bòsnia i Hercegovina", "BIH", "Sarajevo");
        paisos[2] = new Pais("Croàcia", "HRV", "Zagreb");
        paisos[3] = new Pais("Montenegro", "MNE", "Podgorica");
        paisos[4] = new Pais("Sèrbia", "SRB", "Belgrad");

        paisos[0].setPoblacio(3582205);
        paisos[1].setPoblacio(4498976);
        paisos[2].setPoblacio(4800000);
        paisos[3].setPoblacio(630548);
        paisos[4].setPoblacio(8196411);

        StringBuilder b;
        try (RandomAccessFile fitxer = new RandomAccessFile("paisos.dat", "rw")) {
            for (int i = 0; i < paisos.length; i++) {
                b = new StringBuilder(paisos[i].getNom());
                b.setLength(40);
                fitxer.writeInt(i + 1);
                fitxer.writeChars(b.toString());
                fitxer.writeChars(paisos[i].getCodiISO());
                b = new StringBuilder(paisos[i].getCapital());
                b.setLength(40);
                fitxer.writeChars(b.toString());
                fitxer.writeInt(paisos[i].getPoblacio());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        Pais p;
		String nom, capital, codiISO;
		int poblacio;
		try (RandomAccessFile fitxer = new RandomAccessFile("paisos.dat", "r");) {
			while (fitxer.getFilePointer() != fitxer.length()) {
				System.out.println("País: "+fitxer.readInt());
				nom = readChars(fitxer, 40);
				codiISO = readChars(fitxer, 3);
				capital = readChars(fitxer, 40);
				poblacio = fitxer.readInt();
				p = new Pais(nom, codiISO, capital);
				p.setPoblacio(poblacio);
				System.out.println(p);
                System.out.println();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}


        int id, pos;
        Scanner sc = new Scanner(System.in);

        System.out.print("Introdueix número de registre: ");
        id = sc.nextInt();
        sc.nextLine();

        try (RandomAccessFile fitxer = new RandomAccessFile("paisos.dat", "rw")) {
            pos = (id - 1) * 174;

            if (pos < 0 || pos >= fitxer.length())
                throw new IOException("Número de registre invàlid.");

            fitxer.seek(pos);
            nom = readChars(fitxer, 40);
            codiISO = readChars(fitxer, 3);
            capital = readChars(fitxer, 40);
            poblacio = fitxer.readInt();

            System.out.println("\n1. Nom: " + nom);
            System.out.println("2. Codi ISO: " + codiISO);
            System.out.println("3. Capital: " + capital);
            System.out.println("4. Població: " + poblacio);

            System.out.print("\nQuin apartat vols modificar (1-4)? ");
            int opcio = sc.nextInt();
            sc.nextLine();

            switch (opcio) {
                case 1:
                    System.out.print("Nou nom: ");
                    String nouNom = sc.nextLine();
                    StringBuilder bNom = new StringBuilder(nouNom);
                    bNom.setLength(40);
                    fitxer.seek(pos + 4);
                    fitxer.writeChars(bNom.toString());
                    break;
                case 2:
                    System.out.print("Nou codi ISO (3 lletres): ");
                    String nouCodi = sc.nextLine();
                    if (nouCodi.length() == 3) {
                        fitxer.seek(pos + 4 + (40 * 2));
                        fitxer.writeChars(nouCodi);
                    } else {
                        System.out.println("El codi ISO ha de tenir exactament 3 caràcters.");
                    }
                    break;
                case 3:
                    System.out.print("Nova capital: ");
                    String novaCapital = sc.nextLine();
                    StringBuilder bCap = new StringBuilder(novaCapital);
                    bCap.setLength(40);
                    fitxer.seek(pos + 4 + (40 * 2) + (3 * 2));
                    fitxer.writeChars(bCap.toString());
                    break;
                case 4:
                    System.out.print("Nova població: ");
                    int novaPob = sc.nextInt();
                    if (novaPob >= 0) {
                        fitxer.seek(pos + 4 + (40 * 2) + (3 * 2) + (40 * 2));
                        fitxer.writeInt(novaPob);
                    } else {
                        System.out.println("La població ha de ser positiva.");
                    }
                    break;
                default:
                    System.out.println("Opció no vàlida.");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String readChars(RandomAccessFile fitxer, int longitud) throws IOException {
        char[] buffer = new char[longitud];
        for (int i = 0; i < longitud; i++) {
            buffer[i] = fitxer.readChar();
        }
        return new String(buffer).trim();
    }
}
