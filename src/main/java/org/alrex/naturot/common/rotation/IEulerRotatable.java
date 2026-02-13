package org.alrex.naturot.common.rotation;

import javax.annotation.Nullable;
import java.util.Optional;

public interface IEulerRotatable {
    @Nullable
    EulerRotation getRotation();
}
