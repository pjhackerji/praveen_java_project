import java.util.ArrayList;
import java.util.Date;

public class Block {
    
    public String hash;
    public String previousHash;
    public long timeStamp;
    private int nonce;

    // The block's data is now a list of transactions
    public ArrayList<Transaction> transactions = new ArrayList<>();

    public Block(String previousHash) {
        this.previousHash = previousHash;
        this.timeStamp = new Date().getTime();
        this.hash = calculateHash(); // Calculate its hash right away
    }

    public String calculateHash() {
        // We now include all transaction IDs in the hash
        StringBuilder transactionData = new StringBuilder();
        for (Transaction tx : transactions) {
            transactionData.append(tx.transactionId);
        }

        String dataToHash = previousHash
                + Long.toString(timeStamp)
                + Integer.toString(nonce)
                + transactionData.toString();
        
        return StringUtil.applySha256(dataToHash);
    }

    public void mineBlock(int difficulty) {
        String target = new String(new char[difficulty]).replace('\0', '0');
        while (!hash.substring(0, difficulty).equals(target)) {
            nonce++;
            hash = calculateHash();
        }
        System.out.println("Block Mined! Hash: " + hash);
    }

    // Adds a transaction to this block
    public boolean addTransaction(Transaction transaction) {
        if (transaction == null) return false;

        // In full UTXO model we must process the transaction (verify signature, check inputs, update UTXOs)
        if (!transaction.processTransaction(MyCrypto.UTXOs)) {
            System.out.println("Transaction failed to process. Discarded.");
            return false;
        }

        transactions.add(transaction);
        System.out.println("Transaction successfully added to Block");
        return true;
    }
}