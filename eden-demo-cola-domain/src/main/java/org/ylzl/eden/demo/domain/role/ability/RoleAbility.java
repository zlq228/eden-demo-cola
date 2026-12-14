package org.ylzl.eden.demo.domain.role.ability;

public interface RoleAbility {
	/**
	 * 校验角色描述长度
	 * @param description
	 * @return
	 */
	boolean validateDescriptionStrength(String description);


	/**
	 * 校验角色排序合法性
	 * @param sort
	 * @return
	 */
	boolean validateSort(int sort);
}
