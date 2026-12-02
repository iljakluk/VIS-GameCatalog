package cz.vis.identitymap;

import lombok.Value;

@Value
public class IdentityKey {

    Class<?> type;
    int id;
}
