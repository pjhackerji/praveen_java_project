import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyCrypto {

    public static List<Block> blockchain = new ArrayList<>();
    public static int difficulty = 3;
    public static Wallet walletA;
    public static Wallet walletB;
    // A simple global UTXO pool for this single-node demo
    public static Map<String, TransactionOutput> UTXOs = new HashMap<>();

    /**
     * Main entry point
     */
    public static void main(String[] args) {
        
        // --- SET UP THE BLOCKCHAIN ---
        System.out.println("Setting up the blockchain (single-node mode)...");
        walletA = new Wallet();
        walletB = new Wallet();
        Wallet coinbase = new Wallet();

    // --- THE GENESIS TRANSACTION ---
    // create a simple transaction from coinbase to walletA for 100 coins
    Transaction genesisTransaction = new Transaction(coinbase.publicKey, walletA.publicKey, 100f, null);
    // sign it with coinbase private key
    genesisTransaction.generateSignature(coinbase.privateKey);

    // Manually create the genesis output and add to UTXOs
    genesisTransaction.transactionId = "0"; // manually set id for genesis
    TransactionOutput genesisOutput = new TransactionOutput(walletA.publicKey, 100f, genesisTransaction.transactionId);
    genesisTransaction.outputs.add(genesisOutput);
    UTXOs.put(genesisOutput.id, genesisOutput);

    // --- THE GENESIS BLOCK ---
    System.out.println("Creating and Mining Genesis Block...");
    Block genesisBlock = new Block("0");
        // For genesis, we already created the output and added it to UTXOs; add the transaction without processing inputs
        genesisBlock.transactions.add(genesisTransaction);
        addBlock(genesisBlock);

        // --- DEMO: balances and a sample transfer ---
        System.out.println();
        System.out.println("Balances before transfer:");
        System.out.println("WalletA: " + walletA.getBalance(UTXOs));
        System.out.println("WalletB: " + walletB.getBalance(UTXOs));

        System.out.println("\nWalletA is attempting to send 40.0 coins to WalletB...");
        Transaction tx1 = walletA.sendFunds(walletB.publicKey, 40f, UTXOs);
        if (tx1 != null) {
            Block block1 = new Block(genesisBlock.hash);
            if (block1.addTransaction(tx1)) {
                addBlock(block1);
            }
        } else {
            System.out.println("Transaction creation failed (insufficient funds)");
        }

        System.out.println();
        System.out.println("Balances after transfer:");
        System.out.println("WalletA: " + walletA.getBalance(UTXOs));
        System.out.println("WalletB: " + walletB.getBalance(UTXOs));

        System.out.println("Genesis setup complete. Current chain size: " + blockchain.size());
    }

    /**
     * Helper method to add a block to the chain
     */
    public static void addBlock(Block newBlock) {
        newBlock.mineBlock(difficulty);
        blockchain.add(newBlock);
        System.out.println("Block added. Current chain size: " + blockchain.size());
    }

    /**
     * Re-using our chain validation logic
     */
    public static boolean isChainValid() {
        // ... (This method is unchanged) ...
        Block currentBlock;
        Block previousBlock;
        String hashTarget = new String(new char[difficulty]).replace('\0', '0');
        // No UTXO tracking in this simplified implementation; just basic block + transaction signature checks
        if (blockchain.isEmpty()) return true;

        for (int i = 1; i < blockchain.size(); i++) {
            currentBlock = blockchain.get(i);
            previousBlock = blockchain.get(i - 1);

            if (!currentBlock.hash.equals(currentBlock.calculateHash())) {
                System.out.println("! Current Hashes not equal");
                return false;
            }
            if (!currentBlock.previousHash.equals(previousBlock.hash)) {
                System.out.println("! Previous Hashes not equal");
                return false;
            }
            if (!currentBlock.hash.substring(0, difficulty).equals(hashTarget)) {
                System.out.println("! This block hasn't been mined");
                return false;
            }
            
            for (int t = 0; t < currentBlock.transactions.size(); t++) {
                Transaction currentTx = currentBlock.transactions.get(t);
                if(!currentTx.verifySignature()) {
                    System.out.println("! Signature on Transaction(" + t + ") is Invalid");
                    return false; 
                }
            }
        }
        return true;
    }
}