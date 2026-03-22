package com.sunking.payg.web;

import com.sunking.payg.dto.request.AssignDeviceRequest;
import com.sunking.payg.dto.request.RegisterDeviceRequest;
import com.sunking.payg.dto.response.DeviceResponse;
import com.sunking.payg.dto.response.DeviceStatusResponse;
import com.sunking.payg.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/devices")
@Tag(name = "Devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {

        this.deviceService = deviceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a solar device (inventory)")
    public DeviceResponse register(@Valid @RequestBody RegisterDeviceRequest request) {

        return deviceService.register(request);
    }

    @PostMapping("/{id}/assign")
    @Operation(summary = "Assign a device to a customer")
    public DeviceResponse assign(@PathVariable Long id, @Valid @RequestBody AssignDeviceRequest request) {

        return deviceService.assign(id, request);
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Operational status for PAYG enforcement")
    public DeviceStatusResponse status(@PathVariable Long id) {

        return deviceService.getStatus(id);
    }

}
