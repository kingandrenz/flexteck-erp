package com.flexteck.erp;

import org.springframework.modulith.core.ApplicationModules;
import org.junit.jupiter.api.Test;

class ModularityTests {
    @Test
    void verifiesModuleStructure() {
        ApplicationModules modules = ApplicationModules.of(FlexTeckErpApplication.class);
        modules.verify();
    }
}
