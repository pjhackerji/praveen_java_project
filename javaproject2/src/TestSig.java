import java.security.*;

public class TestSig {
    public static void main(String[] args) throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
        kpg.initialize(256);
        KeyPair kp = kpg.generateKeyPair();
        String msg = "hello";
        byte[] sig = StringUtil.applyECDSASig(kp.getPrivate(), msg);
        System.out.println("sig len=" + (sig == null ? 0 : sig.length));
        boolean ok = StringUtil.verifyECDSASig(kp.getPublic(), msg, sig);
        System.out.println("verified=" + ok);
    }
}
