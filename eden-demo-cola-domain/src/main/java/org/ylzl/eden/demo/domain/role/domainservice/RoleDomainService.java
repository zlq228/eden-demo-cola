package org.ylzl.eden.demo.domain.role.domainservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.ylzl.eden.demo.domain.role.ability.RoleAbility;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.valueobject.RoleCode;
import org.ylzl.eden.demo.domain.role.valueobject.RoleName;
import org.ylzl.eden.spring.framework.error.ClientAssert;

@Service
public class RoleDomainService {

	@Autowired
	private RoleAbility roleAbility;


	public Role registerRole(String codeStr, String nameStr, String description, int sort) {
		RoleCode code = RoleCode.of(codeStr);
		RoleName name = RoleName.of(nameStr);
		ClientAssert.isTrue(roleAbility.validateDescriptionStrength(description),
			"ROLE-REG-003", "Description rejected by extension strategy");
		ClientAssert.isTrue(roleAbility.validateSort(sort),
			"ROLE-REG-003", "Description rejected by extension strategy");
		Role role = Role.create(code, name, description, sort);
		return role;
	}
}
