package com.team1.deskapi.desk.controllers;

import com.team1.deskapi.desk.dtos.common.PageResult;
import com.team1.deskapi.desk.dtos.floor.CreateFloorRequest;
import com.team1.deskapi.desk.dtos.floor.FloorResponse;
import com.team1.deskapi.desk.dtos.floor.UpdateFloorRequest;
import com.team1.deskapi.desk.service.FloorService;
import com.team1.deskapi.desk.web.pagination.SafePageable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/v{version}/floors", version = "1")
public class FloorController {

    private final FloorService floorService;

    @PostMapping
    public ResponseEntity<FloorResponse> createFloor(
            @RequestBody @Valid CreateFloorRequest request
    ) {
        FloorResponse floor = floorService.createFloor(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(floor.id())
                .toUri();

        return ResponseEntity.created(location).body(floor);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FloorResponse> getFloorById(@PathVariable UUID id) {
        return ResponseEntity.ok(floorService.getFloorById(id));
    }

    @GetMapping
    public ResponseEntity<PageResult<FloorResponse>> getAllFloors(
            @SafePageable Pageable pageable
    ) {
        return ResponseEntity.ok(floorService.getAllFloors(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FloorResponse> updateFloor(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateFloorRequest request
    ) {
        return ResponseEntity.ok(floorService.updateFloor(id, request));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<FloorResponse> activateFloor(@PathVariable UUID id) {
        return ResponseEntity.ok(floorService.activateFloor(id));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<FloorResponse> deactivateFloor(@PathVariable UUID id) {
        return ResponseEntity.ok(floorService.deactivateFloor(id));
    }
}
