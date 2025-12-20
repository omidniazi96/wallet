package ir.omid.wallet.service.mapper;

import ir.omid.wallet.dto.UserPatchDTO;
import ir.omid.wallet.dto.UserQueryDTO;
import ir.omid.wallet.entity.User;

public class UserMapper {
    public static UserQueryDTO toQueryDTO(User user) {
        return new UserQueryDTO(user.getName(), user.getKeycloakId(), user.getWallet() == null ? null : user.getWallet().getPublicId());
    }

    public static void applyPatch(UserPatchDTO patchDTO, User user) {
        patchDTO.name().ifPresent(user::setName);
    }
}
