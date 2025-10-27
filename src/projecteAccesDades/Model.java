
import java.io.*;
import java.util.*;

public class Model {
    public static final String FITXER_PARAULES = "paraules.dat";
    public static final String FITXER_CONFIGURACIO = "config.bin";
    public static final int CARACT_PARAULA = 25;
    public static final int BYTES_REGISTRE = CARACT_PARAULA * 2 + 4;

    public static class RegistreParaula {
        public String paraula;
        public int punts;

        public RegistreParaula(String p, int pts) { paraula = p; punts = pts; }
    }

    public static class Configuracio {
        public String autor;
        public int intentsMaxims;

        public Configuracio(String a, int m) { autor = a; intentsMaxims = m; }
    }

    public int numParaules() {
    File f = new File(FITXER_PARAULES);
    if (!f.exists()) return 0;
    return (int)(f.length() / BYTES_REGISTRE);
    }

    private String omplirParaula(String p) {
    if (p.length() > CARACT_PARAULA) return p.substring(0, CARACT_PARAULA);
        StringBuilder sb = new StringBuilder(p);
    while (sb.length() < CARACT_PARAULA) sb.append(' ');
        return sb.toString();
    }

    public RegistreParaula llegirParaula(int index) {
        try (RandomAccessFile raf = new RandomAccessFile(FITXER_PARAULES, "r")) {
            long pos = (long)index * BYTES_REGISTRE;
            if (pos >= raf.length()) return null;
            raf.seek(pos);
            StringBuilder sb = new StringBuilder();
            for (int i=0;i<CARACT_PARAULA;i++) sb.append(raf.readChar());
            String paraula = sb.toString().trim();
            int punts = raf.readInt();
            return new RegistreParaula(paraula, punts);
        } catch (IOException e) {
            return null;
        }
    }

    public RegistreParaula paraulaAleatoria() {
        int n = numParaules();
        if (n == 0) return null;
        int idx = new Random().nextInt(n);
        return llegirParaula(idx);
    }

    public void afegirParaula(String paraula, int punts) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(FITXER_PARAULES, "rw")) {
            raf.seek(raf.length());
            String pw = omplirParaula(paraula);
            for (int i=0;i<CARACT_PARAULA;i++) raf.writeChar(pw.charAt(i));
            raf.writeInt(punts);
        }
    }

    public boolean editarParaula(int index, String paraula, int punts) {
        try (RandomAccessFile raf = new RandomAccessFile(FITXER_PARAULES, "rw")) {
            long pos = (long)index * BYTES_REGISTRE;
            if (pos >= raf.length()) return false;
            raf.seek(pos);
            String pw = omplirParaula(paraula);
            for (int i=0;i<CARACT_PARAULA;i++) raf.writeChar(pw.charAt(i));
            raf.writeInt(punts);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public Configuracio llegirConfig() {
    File f = new File(FITXER_CONFIGURACIO);
        if (!f.exists()) {
            Configuracio c = new Configuracio("Oriol Dorado Galofré", 7);
            escriureConfig(c);
            return c;
        }
        try (DataInputStream dis = new DataInputStream(new FileInputStream(f))) {
            String v = dis.readUTF();
            int m = dis.readInt();
            return new Configuracio(v,m);
        } catch (IOException e) {
            return new Configuracio("1.0", 10);
        }
    }

    public boolean escriureConfig(Configuracio c) {
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(FITXER_CONFIGURACIO))) {
            dos.writeUTF(c.autor);
            dos.writeInt(c.intentsMaxims);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean modificarIntentsMaxims(int nousIntents) {
        Configuracio c = llegirConfig();
        if (c == null) c = new Configuracio("Oriol Dorado Galofré", nousIntents);
        c.intentsMaxims = nousIntents;
        return escriureConfig(c);
    }

    public User obtenirUsuari(String nomUsuari) {
        File f = new File(nomUsuari + ".dat");
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object o = ois.readObject();
            if (o instanceof User) return (User)o;
        } catch (Exception e) {
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String linia = br.readLine();
                if (linia == null) return null;
                String[] dades = linia.split(":");
                if (dades.length == 5) {
                    User u = new User(dades[0], dades[1], dades[2], "1".equals(dades[3].trim()), Integer.parseInt(dades[4].trim()));
                    escriureUsuari(u);
                    return u;
                }
            } catch (Exception ex) { return null; }
        }
        return null;
    }

    public boolean escriureUsuari(User u) {
        File f = new File(u.getUsuari() + ".dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(f))) {
            oos.writeObject(u);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean actualitzarPuntsUsuari(String nomUsuari, int delta) {
        User u = obtenirUsuari(nomUsuari);
        if (u == null) return false;
        u.setPunts(u.getPunts() + delta);
        return escriureUsuari(u);
    }

    public Map<String,Integer> llistaUsuaris() {
        Map<String,Integer> m = new HashMap<>();
        File dir = new File(".");
        for (File f : dir.listFiles()) {
            if (!f.isFile()) continue;
            String name = f.getName();
            if (!name.endsWith(".dat")) continue;
            if (name.equals(FITXER_PARAULES)) continue;
            if (name.equals(FITXER_CONFIGURACIO)) continue;
            try {
                String base = name.substring(0, name.length() - 4);
                User u = obtenirUsuari(base);
                if (u != null) m.put(u.getUsuari(), u.getPunts());
            } catch (Exception e) { }
        }
        return m;
    }

    public int verificaLogin(String nomUsuari, String contrassenya) {
        User u = obtenirUsuari(nomUsuari);
        if (u == null) return 0;
        if (u.getContrasenya().equals(contrassenya)) return 2;
        return 1;
    }

    public boolean registrarUsuari(String nom, String nomUsuari, String contrassenya) {
        User existing = obtenirUsuari(nomUsuari);
    if (existing != null) return true;
        User user = new User(nom, nomUsuari, contrassenya, false, 0);
        return !escriureUsuari(user);
    }

    public int afegirAdmin(String nomUsuariAfegir, String nomUsuariAdmin, String contrassenyaAdmin) {
        User admin = obtenirUsuari(nomUsuariAdmin);
        if (admin == null) return 0;
        if (!admin.esAdmin()) return 3;
        if (!admin.getContrasenya().equals(contrassenyaAdmin)) return 1;
        User target = obtenirUsuari(nomUsuariAfegir);
        if (target == null) return 4;
        target.setAdmin(true);
        if (escriureUsuari(target)) return 2;
        return 0;
    }
}
