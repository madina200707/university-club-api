package edu.university.clubs.controller;

import edu.university.clubs.dto.MembershipRequest;
import edu.university.clubs.dto.MembershipResponse;
import edu.university.clubs.dto.RoleChangeRequest;
import edu.university.clubs.service.MembershipService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    /** A student joins a club. */
    @PostMapping
    public ResponseEntity<MembershipResponse> join(@Valid @RequestBody MembershipRequest request) {
        MembershipResponse created = membershipService.join(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/memberships/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public MembershipResponse getById(@PathVariable("id") Long id) {
        return membershipService.findById(id);
    }

    /** Change only the role of a membership - therefore PATCH, not PUT. */
    @PatchMapping("/{id}")
    public MembershipResponse changeRole(@PathVariable("id") Long id, @Valid @RequestBody RoleChangeRequest request) {
        return membershipService.changeRole(id, request);
    }

    /** The student leaves the club (membership status becomes LEFT). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> leave(@PathVariable("id") Long id) {
        membershipService.leave(id);
        return ResponseEntity.noContent().build();
    }
}
