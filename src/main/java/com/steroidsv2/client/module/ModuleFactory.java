package com.steroidsv2.client.module;

/** Creates one module instance for a registered descriptor. */
public interface ModuleFactory {
    ClientModule create(ModuleContext context);
}
