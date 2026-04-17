package net.neoforged.neoforge.capabilities;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public final class Capabilities {
    public static final class ItemHandler {
        public static final CapabilityToken<IItemHandlerModifiable> BLOCK = new CapabilityToken<>();
        public static final CapabilityToken<IItemHandlerModifiable> ITEM = new CapabilityToken<>();

        private ItemHandler() {
        }
    }

    public static final class FluidHandler {
        public static final CapabilityToken<IFluidHandler> BLOCK = new CapabilityToken<>();
        public static final CapabilityToken<IFluidHandler> ITEM = new CapabilityToken<>();

        private FluidHandler() {
        }
    }

    public static final class EnergyStorage {
        public static final CapabilityToken<IEnergyStorage> BLOCK = new CapabilityToken<>();
        public static final CapabilityToken<IEnergyStorage> ITEM = new CapabilityToken<>();

        private EnergyStorage() {
        }
    }

    private Capabilities() {
    }

    public static final class CapabilityToken<T> {
        public T getCapability(Object... ignored) {
            return null;
        }
    }
}
