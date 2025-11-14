import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Wallet {
    
    public PrivateKey privateKey;
    public PublicKey publicKey;

    public Wallet() {
        generateKeyPair();
    }

    private void generateKeyPair() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
            SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
            ECGenParameterSpec ecSpec = new ECGenParameterSpec("secp256r1");

            keyGen.initialize(ecSpec, random);
            KeyPair keyPair = keyGen.generateKeyPair();

            privateKey = keyPair.getPrivate();
            publicKey = keyPair.getPublic();
            
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Returns balance by scanning UTXOs
    public float getBalance(Map<String, TransactionOutput> UTXOs) {
        float total = 0;
        for (Map.Entry<String, TransactionOutput> item : UTXOs.entrySet()) {
            TransactionOutput UTXO = item.getValue();
            if (UTXO.isMine(publicKey)) {
                total += UTXO.value;
            }
        }
        return total;
    }

    // Creates a new transaction to send funds. Returns the Transaction object (null if insufficient funds)
    public Transaction sendFunds(PublicKey recipient, float value, Map<String, TransactionOutput> UTXOs) {
        if (getBalance(UTXOs) < value) {
            System.out.println("Not Enough funds to send transaction. Transaction Discarded.");
            return null;
        }

        // create inputs from UTXOs owned by this wallet
        List<TransactionInput> inputs = new ArrayList<>();

        float total = 0;
        for (Map.Entry<String, TransactionOutput> item : UTXOs.entrySet()) {
            TransactionOutput UTXO = item.getValue();
            if (UTXO.isMine(publicKey)) {
                total += UTXO.value;
                inputs.add(new TransactionInput(UTXO.id));
                if (total >= value) break;
            }
        }

        Transaction newTransaction = new Transaction(publicKey, recipient, value, inputs);
        newTransaction.generateSignature(privateKey);
        return newTransaction;
    }
}