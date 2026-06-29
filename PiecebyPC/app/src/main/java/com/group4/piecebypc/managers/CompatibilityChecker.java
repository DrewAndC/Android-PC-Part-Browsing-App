package com.group4.piecebypc.managers;

import com.group4.piecebypc.models.CPU;
import com.group4.piecebypc.models.GPU;
import com.group4.piecebypc.models.Motherboard;
import com.group4.piecebypc.models.PSU;

// note: a change we made for tidying up the architecture was deleting ICompatibilityCheckable,
// which was mentioned in our design docs, but it wasn't really useful and everything could be
// done in this file (CompatibilityChecker) anyway.
public class CompatibilityChecker {
    private static final double POWER_HEADROOM_MULTIPLIER = 1.3;

    public boolean isCpuCompatibleWithMotherboard(CPU cpu, Motherboard motherboard) {
        if (cpu == null || motherboard == null) {
            return false;
        }

        String cpuSocket = cpu.getSocket();
        String motherboardSocket = motherboard.getSocket();
        if (!isKnownValue(cpuSocket) || !isKnownValue(motherboardSocket)) {
            return false;
        }

        return cpuSocket.trim().equalsIgnoreCase(motherboardSocket.trim());
    }

    public boolean isPowerSupplyEnough(CPU cpu, GPU gpu, PSU psu) {
        if (cpu == null || gpu == null || psu == null) {
            return false;
        }

        int requiredWattage = getRequiredWattage(cpu, gpu);
        int availableWattage = psu.getWattage();
        return requiredWattage > 0
                && availableWattage > 0
                && availableWattage >= requiredWattage;
    }

    public int getRequiredWattage(CPU cpu, GPU gpu) {
        if (cpu == null || gpu == null) {
            return 0;
        }

        int cpuPowerDraw = cpu.getPowerDraw();
        int gpuPowerDraw = gpu.getPowerDraw();
        if (cpuPowerDraw <= 0 || gpuPowerDraw <= 0) {
            return 0;
        }

        return (int) Math.ceil(
                (cpuPowerDraw + gpuPowerDraw) * POWER_HEADROOM_MULTIPLIER
        );
    }

    private boolean isKnownValue(String value) {
        return value != null
                && !value.trim().isEmpty()
                && !"Unknown".equalsIgnoreCase(value.trim());
    }
}
