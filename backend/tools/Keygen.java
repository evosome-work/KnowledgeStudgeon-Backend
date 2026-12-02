// Утилита генерации RSA-пары для подписи access-токенов (RS256).
// Запуск из корня репозитория:  java backend/tools/Keygen.java [outdir]
// openssl на машине не требуется. Вывод: outdir/jwt-private.pem, outdir/jwt-public.pem
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

public final class Keygen {
    public static void main(String[] args) throws Exception {
        var outDir = Path.of(args.length > 0 ? args[0] : "keys");
        Files.createDirectories(outDir);

        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();

        writePem(outDir.resolve("jwt-private.pem"), "PRIVATE KEY", pair.getPrivate().getEncoded());
        writePem(outDir.resolve("jwt-public.pem"), "PUBLIC KEY", pair.getPublic().getEncoded());

        System.out.println("RSA keypair written to " + outDir.toAbsolutePath());
        System.out.println("  private: jwt-private.pem (2048-bit, PKCS#8)");
        System.out.println("  public:  jwt-public.pem");
    }

    private static void writePem(Path file, String label, byte[] der) throws Exception {
        String body = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(der);
        Files.writeString(file, "-----BEGIN " + label + "-----\n" + body + "\n-----END " + label + "-----\n");
    }
}
