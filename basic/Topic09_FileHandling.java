import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * TOPIC 9: FILE HANDLING AND SERIALIZATION
 * Demo files are created in a temp folder and cleaned up at the end.
 */
public class Topic09_FileHandling {

    static String dir;

    public static void main(String[] args) throws Exception {
        File base = Files.createTempDirectory("java-file-demo").toFile();
        dir = base.getAbsolutePath() + File.separator;

        fileClass();
        fileWriterReader();
        bufferedIO();
        byteStreams();
        characterStreams();
        serialization();
        nioFiles();
        scannerFromFile();

        // cleanup
        for (File f : Objects.requireNonNull(base.listFiles())) f.delete();
        base.delete();
        System.out.println("cleaned up");
    }

    // 9.1 FILE CLASS (represents a path; file may or may not exist) -------
    static void fileClass() throws IOException {
        System.out.println("--- File class ---");
        File f = new File(dir + "demo.txt");
        System.out.println("exists before: " + f.exists());
        System.out.println(f.createNewFile() + " " + f.exists() + " " + f.isFile() + " " + f.isDirectory());
        System.out.println(f.getName() + " | parent ok=" + (f.getParent() != null) + " | " + f.length() + " bytes");
        System.out.println(f.canRead() + " " + f.canWrite());
        File folder = new File(dir + "sub/inner");
        System.out.println("mkdirs: " + folder.mkdirs());
        new File(dir + "a.txt").createNewFile();
        String[] names = new File(dir).list();                         // list contents
        Arrays.sort(names);
        System.out.println(Arrays.toString(names));
        for (File child : new File(dir).listFiles()) System.out.print((child.isDirectory() ? "[D]" : "[F]") + child.getName() + " ");
        System.out.println();
        File renamed = new File(dir + "renamed.txt");
        System.out.println(f.renameTo(renamed) + " " + renamed.delete() + " " + new File(dir + "a.txt").delete());
        new File(dir + "sub/inner").delete(); new File(dir + "sub").delete();
    }

    // 9.2 FILEWRITER / FILEREADER (character, one char at a time) ---------
    static void fileWriterReader() throws IOException {
        System.out.println("--- FileWriter / FileReader ---");
        try (FileWriter fw = new FileWriter(dir + "fw.txt")) {         // overwrites
            fw.write("Hello\n");
            fw.write("World");
        }
        try (FileWriter fw = new FileWriter(dir + "fw.txt", true)) {   // true = APPEND
            fw.write("\nAppended");
        }
        try (FileReader fr = new FileReader(dir + "fw.txt")) {
            int ch;
            while ((ch = fr.read()) != -1) System.out.print((char) ch);   // -1 = EOF
        }
        System.out.println();
    }

    // 9.3 BUFFEREDREADER / BUFFEREDWRITER (efficient, line-based) ---------
    static void bufferedIO() throws IOException {
        System.out.println("--- Buffered ---");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dir + "bw.txt"))) {
            bw.write("line one"); bw.newLine();
            bw.write("line two"); bw.newLine();
            bw.write("42 3.5");
        }
        try (BufferedReader br = new BufferedReader(new FileReader(dir + "bw.txt"))) {
            String line;
            while ((line = br.readLine()) != null) System.out.println("read: " + line);   // null = EOF
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(dir + "pw.txt"))) {   // printf-style writing
            pw.printf("%s scored %d%n", "Yash", 95);
            pw.println("done");
        }
        // Read keyboard input: BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    }

    // 9.4 + 9.5 INPUTSTREAM / OUTPUTSTREAM (BYTES) -----------------------
    // Byte streams: binary data (images, pdf, zip). Char streams: text (Reader/Writer, handle encoding).
    static void byteStreams() throws IOException {
        System.out.println("--- Byte Streams ---");
        byte[] data = {72, 101, 108, 108, 111};
        try (FileOutputStream fos = new FileOutputStream(dir + "bytes.bin")) {
            fos.write(data);
            fos.write(33);
        }
        try (FileInputStream fis = new FileInputStream(dir + "bytes.bin")) {
            int b;
            while ((b = fis.read()) != -1) System.out.print((char) b);
            System.out.println();
        }
        // Copy file using buffer (works for ANY file type)
        try (InputStream in = new BufferedInputStream(new FileInputStream(dir + "bytes.bin"));
             OutputStream out = new BufferedOutputStream(new FileOutputStream(dir + "copy.bin"))) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        }
        System.out.println("copied size = " + new File(dir + "copy.bin").length());
        // In-memory streams
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write("mem".getBytes());
        System.out.println(baos.toString());
        // Data streams: primitives in binary
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(dir + "d.bin"))) {
            dos.writeInt(100); dos.writeDouble(2.5); dos.writeUTF("hi");
        }
        try (DataInputStream dis = new DataInputStream(new FileInputStream(dir + "d.bin"))) {
            System.out.println(dis.readInt() + " " + dis.readDouble() + " " + dis.readUTF());   // same order!
        }
    }

    static void characterStreams() throws IOException {
        System.out.println("--- Character Streams (encoding aware) ---");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(dir + "utf.txt"), StandardCharsets.UTF_8)) {
            w.write("नमस्ते Java");
        }
        try (Reader r = new InputStreamReader(new FileInputStream(dir + "utf.txt"), StandardCharsets.UTF_8)) {
            char[] buf = new char[50];
            int n = r.read(buf);
            System.out.println(new String(buf, 0, n));
        }
    }

    // 9.6 SERIALIZATION / DESERIALIZATION (object <-> bytes) --------------
    static class Address implements Serializable {
        String city;
        Address(String c) { city = c; }
    }
    static class User implements Serializable {
        private static final long serialVersionUID = 1L;               // version check on deserialize
        String name;
        int age;
        transient String password;                                     // transient: NOT serialized (-> null)
        static String appName = "demo";                                // static: NOT serialized
        Address address;                                               // must also be Serializable
        User(String n, int a, String p, Address ad) { name = n; age = a; password = p; address = ad; }
        public String toString() { return name + "," + age + "," + password + "," + address.city; }
    }
    static void serialization() throws Exception {
        System.out.println("--- Serialization ---");
        User u = new User("Yash", 21, "secret", new Address("Delhi"));
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(dir + "user.ser"))) {
            oos.writeObject(u);                                        // serialize
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(dir + "user.ser"))) {
            User back = (User) ois.readObject();                       // deserialize
            System.out.println(back);                                  // password -> null
        }
        // Not Serializable -> NotSerializableException. Child of Serializable parent is Serializable.
        // Constructor is NOT called during deserialization. Custom: writeObject/readObject, or Externalizable.
    }

    // BONUS: java.nio.file (modern, simpler) -----------------------------
    static void nioFiles() throws IOException {
        System.out.println("--- NIO Files ---");
        Path p = Paths.get(dir, "nio.txt");
        Files.writeString(p, "alpha\nbeta\ngamma");
        System.out.println(Files.readString(p).length());
        List<String> lines = Files.readAllLines(p);
        System.out.println(lines);
        Files.write(p, List.of("x", "y"), StandardOpenOption.APPEND);
        try (var stream = Files.lines(p)) { System.out.println(stream.filter(s -> s.length() == 1).toList()); }
        System.out.println(Files.exists(p) + " " + Files.size(p) + " " + p.getFileName());
        Files.copy(p, Paths.get(dir, "nio2.txt"), StandardCopyOption.REPLACE_EXISTING);
        Files.move(Paths.get(dir, "nio2.txt"), Paths.get(dir, "nio3.txt"), StandardCopyOption.REPLACE_EXISTING);
        Files.delete(Paths.get(dir, "nio3.txt"));
        System.out.println(Files.deleteIfExists(Paths.get(dir, "nio3.txt")));
    }

    static void scannerFromFile() throws IOException {
        System.out.println("--- Scanner from file ---");
        try (Scanner sc = new Scanner(new File(dir + "bw.txt"))) {
            while (sc.hasNextLine()) System.out.println(">" + sc.nextLine());
        }
        // Word count example
        Map<String, Integer> wc = new TreeMap<>();
        for (String w : "to be or not to be".split(" ")) wc.merge(w, 1, Integer::sum);
        System.out.println(wc);
    }
}
