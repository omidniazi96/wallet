package ir.omid.wallet.dto.events;

import ir.omid.wallet.entity.User;

public record UserProfileUpdatedEvent(User preUpdate, User pastUpdate) {
}
