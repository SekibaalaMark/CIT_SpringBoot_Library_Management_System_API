package cit.backen.library.management.system.member.dto;


import java.io.Serializable;

public record MemberResponse(
        Long id,
        String ninNumber,
        String firstName,
        String lastName,
        String username
) implements Serializable {}