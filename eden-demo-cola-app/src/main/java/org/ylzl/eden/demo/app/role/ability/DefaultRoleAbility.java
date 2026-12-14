package org.ylzl.eden.demo.app.role.ability;

import org.springframework.stereotype.Component;
import org.ylzl.eden.demo.domain.role.ability.RoleAbility;

@Component
public class DefaultRoleAbility implements RoleAbility {

	@Override
	public boolean validateDescriptionStrength(String description) {
		if (description != null && description.trim().length() > 200) {
			return false;
		}
		return true;
	}

	@Override
	public boolean validateSort(int sort) {
		if (sort < 0) {
			return false;
		}
		return true;
	}
}
