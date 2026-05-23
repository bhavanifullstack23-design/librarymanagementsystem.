package com.library.service;

import com.library.dto.request.MemberRequest;
import com.library.dto.response.MemberResponse;

import java.util.List;

public interface MemberService {

    List<MemberResponse> getAllMembers();

    MemberResponse getMemberById(Long id);

    MemberResponse createMember(MemberRequest request);

    MemberResponse updateMember(Long id, MemberRequest request);

    MemberResponse deactivateMember(Long id);

    MemberResponse activateMember(Long id);
}
