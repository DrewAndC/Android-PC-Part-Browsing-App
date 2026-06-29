package com.group4.piecebypc.managers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import com.group4.piecebypc.models.CPU;
import com.group4.piecebypc.models.GPU;
import com.group4.piecebypc.models.Motherboard;
import com.group4.piecebypc.models.PSU;

import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CompatibilityCheckerTest {
    private final CompatibilityChecker checker = new CompatibilityChecker();

    @Test
    public void socketCheck_returnsFalseForMissingProductsOrSpecs() {
        CPU cpuWithoutSpecs = new CPU(
                "cpu", "CPU", 0, "", "", "", "", null, 0, null
        );
        Motherboard motherboardWithoutSpecs = new Motherboard(
                "mobo", "Motherboard", 0, "", "", "", "", null, 0, null
        );

        assertFalse(checker.isCpuCompatibleWithMotherboard(null, motherboardWithoutSpecs));
        assertFalse(checker.isCpuCompatibleWithMotherboard(cpuWithoutSpecs, null));
        assertFalse(checker.isCpuCompatibleWithMotherboard(
                cpuWithoutSpecs,
                motherboardWithoutSpecs
        ));
    }

    @Test
    public void socketCheck_returnsFalseForBlankSocket() {
        CPU cpu = createCpu("", 65);
        Motherboard motherboard = createMotherboard("AM5");

        assertFalse(checker.isCpuCompatibleWithMotherboard(cpu, motherboard));
    }

    @Test
    public void powerCheck_returnsFalseForMissingOrInvalidPowerValues() {
        CPU cpuWithoutPower = createCpu("AM5", 0);
        GPU gpu = createGpu(200);
        PSU psu = createPsu(750);

        assertFalse(checker.isPowerSupplyEnough(null, gpu, psu));
        assertFalse(checker.isPowerSupplyEnough(cpuWithoutPower, gpu, psu));
        assertFalse(checker.isPowerSupplyEnough(createCpu("AM5", 65), gpu, createPsu(0)));
        assertEquals(0, checker.getRequiredWattage(cpuWithoutPower, gpu));
    }

    private CPU createCpu(String socket, int powerDraw) {
        Map<String, Object> specs = new HashMap<>();
        specs.put("socket", socket);
        specs.put("powerDraw", powerDraw);
        return new CPU("cpu", "CPU", 0, "", "", "", "", Collections.emptyList(), 0, specs);
    }

    private GPU createGpu(int powerDraw) {
        Map<String, Object> specs = new HashMap<>();
        specs.put("powerDraw", powerDraw);
        return new GPU("gpu", "GPU", 0, "", "", "", "", Collections.emptyList(), 0, specs);
    }

    private Motherboard createMotherboard(String socket) {
        Map<String, Object> specs = new HashMap<>();
        specs.put("socket", socket);
        return new Motherboard(
                "mobo", "Motherboard", 0, "", "", "", "", Collections.emptyList(), 0, specs
        );
    }

    private PSU createPsu(int wattage) {
        Map<String, Object> specs = new HashMap<>();
        specs.put("wattage", wattage);
        return new PSU("psu", "PSU", 0, "", "", "", "", Collections.emptyList(), 0, specs);
    }
}
