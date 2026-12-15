package org.fundaciobit.pluginsib.utils.signature;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.security.MessageDigest;

/**
 * 
 * @author anadal (u80067)
 * 10 dic 2026 13:19:54
 */
public class XadesManifestGeneratorOfDataBeforeTheSignature {

    /**
     * Algorisme de hash amb el qual s'ha calculat prèviament el hash del document original
     * (el que s'envia al servidor de firma en lloc del document).
     * El hash enviat ha d'haver estat calculat amb aquest mateix algorisme.
     * 
     * Valors possibles:
     * <ul>
     *   <li>{@link FileInfoSignature#SIGN_ALGORITHM_SHA1} ("SHA-1")</li>
     *   <li>{@link FileInfoSignature#SIGN_ALGORITHM_SHA256} ("SHA-256")</li>
     *   <li>{@link FileInfoSignature#SIGN_ALGORITHM_SHA384} ("SHA-384")</li>
     *   <li>{@link FileInfoSignature#SIGN_ALGORITHM_SHA512} ("SHA-512")</li>
     * </ul>
     */
    protected String precalculatedHashAlgorithm;

    /**
     * URL al document Original que es vol signar. Aquest document no s'envia al servidor de firma, 
     * només s'envia la seva hash.
     */
    protected String uri;

    /**
     * Hash del document original, calculat amb l'algorisme {@link #precalculatedHashAlgorithm}.
     * Aquest serà el nou fitxer a signar, en lloc del document original. El document original no s'envia al sistema de firma.
     */
    protected byte[] hash;

    public String getPrecalculatedHashAlgorithm() {
        return precalculatedHashAlgorithm;
    }

    public void setPrecalculatedHashAlgorithm(String precalculatedHashAlgorithm) {
        this.precalculatedHashAlgorithm = precalculatedHashAlgorithm;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public byte[] getHash() {
        return hash;
    }

    public void setHash(byte[] hash) {
        this.hash = hash;
    }

    public static XadesManifestGeneratorOfDataBeforeTheSignature generate(File f, String algorithm) throws Exception {
        return generate(f, algorithm, null);
    }

    public static XadesManifestGeneratorOfDataBeforeTheSignature generate(File f, String algorithm, String uri)
            throws Exception {

        if (f == null) {
            // Parametre file en el mètode generate() és null, no es pot generar la hash
            throw new IllegalArgumentException(
                    "File Parameter in the method XadesManifestGeneratorOfDataBeforeTheSignature::generate() is null, cannot generate hash");
        }

        if (f.exists() == false) {
            // Parametre file en el mètode generate() no existeix, no es pot generar la hash
            throw new IllegalArgumentException(
                    "File Parameter in the method XadesManifestGeneratorOfDataBeforeTheSignature::generate() does not exist, cannot generate hash");
        }

        // String algorithm = FileInfoSignature.SIGN_ALGORITHM_SHA256;

        MessageDigest md = MessageDigest.getInstance(algorithm);

        try (InputStream in = Files.newInputStream(f.toPath())) {
            byte[] buffer = new byte[64 * 1024];
            int n;
            while ((n = in.read(buffer)) != -1) {
                md.update(buffer, 0, n);
            }

        }

        byte[] hash = md.digest();

        XadesManifestGeneratorOfDataBeforeTheSignature xadesManifest = new XadesManifestGeneratorOfDataBeforeTheSignature();
        xadesManifest.setPrecalculatedHashAlgorithm(algorithm);
        xadesManifest.setUri(uri);
        xadesManifest.setHash(hash);
        return xadesManifest;
    }

    public static XadesManifestGeneratorOfDataBeforeTheSignature generate(byte[] document, String algorithm)
            throws Exception {
        return generate(document, algorithm, null);
    }

    public static XadesManifestGeneratorOfDataBeforeTheSignature generate(byte[] document, String algorithm, String uri)
            throws Exception {

        if (document == null || document.length == 0) {
            // Parametre document en el mètode generate() és null o buit, no es pot generar la hash
            throw new IllegalArgumentException("Document Parameter in the method "
                    + "XadesManifestGeneratorOfDataBeforeTheSignature::generate() is null or empty, cannot generate hash");
        }

        MessageDigest md = MessageDigest.getInstance(algorithm);
        byte[] hash = md.digest(document);

        XadesManifestGeneratorOfDataBeforeTheSignature xadesManifest = new XadesManifestGeneratorOfDataBeforeTheSignature();
        xadesManifest.setPrecalculatedHashAlgorithm(algorithm);
        xadesManifest.setUri(uri);
        xadesManifest.setHash(hash);
        return xadesManifest;
    }

    public static String generateUriOfFile(File file) throws Exception {

        if (file == null) {
            // Parametre file en el mètode generateUriOfFile() és null, no es pot generar la URI
            throw new IllegalArgumentException("File Parameter in the method "
                    + "XadesManifestGeneratorOfDataBeforeTheSignature::generateUriOfFile() is null, cannot generate URI");
        }

        if (file.exists() == false) {
            // Parametre file en el mètode generateUriOfFile() no existeix, no es pot generar la URI
            throw new IllegalArgumentException("File Parameter in the method "
                    + "XadesManifestGeneratorOfDataBeforeTheSignature::generateUriOfFile() does not exist, cannot generate URI");
        }

        // File.toURI() escapa correctament les barres inverses i la unitat de Windows
        // (genera: file:/C:/dades/.../sample.xml)
        return file.toURI().toString();
    }

    public static String generateUriOfUrl(String url) throws Exception {

        if (url == null || url.trim().isEmpty()) {
            // Parametre url en el mètode generateUriOfUrl() és null o buit, no es pot generar la URI
            throw new IllegalArgumentException("URL Parameter in the method "
                    + "XadesManifestGeneratorOfDataBeforeTheSignature::generateUriOfUrl() is null or empty, cannot generate URI");
        }

        // Si l'usuari ja ha passat una URL, no cal fer res més
        return new URL(url).toURI().toString();
    }

}
