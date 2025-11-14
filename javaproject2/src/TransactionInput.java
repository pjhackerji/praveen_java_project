/**
 * A TransactionInput points to a TransactionOutput that is being spent.
 */
public class TransactionInput {
    public String transactionOutputId; // reference to TransactionOutput -> id
    public TransactionOutput UTXO; // the actual unspent output

    public TransactionInput(String transactionOutputId) {
        this.transactionOutputId = transactionOutputId;
    }
}
