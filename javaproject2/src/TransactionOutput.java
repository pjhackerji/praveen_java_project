import java.security.PublicKey;

/**
 * A TransactionOutput represents an unspent output from a transaction.
 */
public class TransactionOutput {

    public String id;
    public PublicKey recipient; // new owner of these coins
    public float value; // the amount of coins
    public String parentTransactionId; // the id of the transaction this output was created in

    public TransactionOutput(PublicKey recipient, float value, String parentTransactionId) {
        this.recipient = recipient;
        this.value = value;
        this.parentTransactionId = parentTransactionId;
        this.id = StringUtil.applySha256(StringUtil.getStringFromKey(recipient) + Float.toString(value) + parentTransactionId);
    }

    // Check if coin belongs to public key
    public boolean isMine(PublicKey publicKey) {
        return StringUtil.getStringFromKey(publicKey).equals(StringUtil.getStringFromKey(recipient));
    }
}
