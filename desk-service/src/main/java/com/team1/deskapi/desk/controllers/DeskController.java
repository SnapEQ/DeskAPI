package com.team1.deskapi.desk.controllers;

import com.team1.deskapi.desk.dtos.common.PageResult;
import com.team1.deskapi.desk.dtos.desk.CreateDeskRequest;
import com.team1.deskapi.desk.dtos.desk.DeskResponse;
import com.team1.deskapi.desk.dtos.desk.FullUpdateDeskRequest;
import com.team1.deskapi.desk.dtos.desk.PartialUpdateDeskRequest;
import com.team1.deskapi.desk.service.DeskService;
import com.team1.deskapi.desk.web.pagination.SafePageable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping(value = "/v{version}/desks", version = "1")
public class DeskController {

    private final DeskService deskService;

    @PostMapping
    public ResponseEntity<DeskResponse> createDesk(
            @RequestBody @Valid CreateDeskRequest request
    ) {
        DeskResponse desk = deskService.createDesk(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(desk.id())
                .toUri();

        return ResponseEntity.created(location).body(desk);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeskResponse> getDeskById(@PathVariable UUID id) {
        return ResponseEntity.ok(deskService.getDeskById(id));
    }

    @GetMapping
    public ResponseEntity<PageResult<DeskResponse>> getAllDesks(
            @SafePageable Pageable pageable
    ) {
        return ResponseEntity.ok(deskService.getAllDesks(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeskResponse> updateDesk(
            @PathVariable UUID id,
            @RequestBody @Valid FullUpdateDeskRequest request
    ) {
        return ResponseEntity.ok(deskService.updateDesk(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeskResponse> updateDesk(
            @PathVariable UUID id,
            @RequestBody @Valid PartialUpdateDeskRequest request
    ) {
        return ResponseEntity.ok(deskService.updateDesk(id, request));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<DeskResponse> activateDesk(@PathVariable UUID id) {
        return ResponseEntity.ok(deskService.activateDesk(id));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<DeskResponse> deactivateDesk(@PathVariable UUID id) {
        return ResponseEntity.ok(deskService.deactivateDesk(id));
    }
}
