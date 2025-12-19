@SequenceGenerator(
        name = "user_seq_gen",
        sequenceName = "USER_SEQ"
)

@SequenceGenerator(
        name = "wallet_seq_gen",
        sequenceName = "WALLET_SEQ"
)
package ir.omid.wallet.entity;

import jakarta.persistence.SequenceGenerator;