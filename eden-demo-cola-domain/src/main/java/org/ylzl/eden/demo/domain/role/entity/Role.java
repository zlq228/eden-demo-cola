/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.ylzl.eden.demo.domain.role.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ylzl.eden.cola.domain.Entity;
import org.ylzl.eden.demo.domain.role.valueobject.RoleCode;
import org.ylzl.eden.demo.domain.role.valueobject.RoleName;
import org.ylzl.eden.spring.framework.error.ClientAssert;

import java.time.LocalDateTime;

/**
 * 角色聚合根
 *
 * @author <a href="mailto:shiyindaxiaojie@gmail.com">gyl</a>
 * @since 2.4.x
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Role {

	private static final int MAX_DESC_LENGTH = 200;

	/**
	 * 角色ID
	 */
	private Long id;

	/**
	 * 角色编码
	 */
	private RoleCode code;

	/**
	 * 角色名称
	 */
	private RoleName name;

	/**
	 * 角色描述
	 */
	private String description;

	/**
	 * 角色状态
	 */
	private RoleStatus status;

	/**
	 * 排序
	 */
	private Integer sort;

	/**
	 * 创建时间
	 */
	private LocalDateTime createdAt;

	/**
	 * 更新时间
	 */
	private LocalDateTime updatedAt;

	/**
	 * 创建角色
	 */
	public static Role create(RoleCode code, RoleName name, String description, Integer sort) {
		ClientAssert.notNull(code, "ROLE-001", "角色编码不能为空");
		ClientAssert.notNull(name, "ROLE-003", "角色名称不能为空");
		ClientAssert.isTrue(!code.isSystemReserved(), "ROLE-007", "不允许手动创建系统保留编码的角色");
		validateDescription(description);
		int finalSort = (sort == null) ? 0 : sort;
		validateSort(finalSort);

		Role role = new Role();
		role.code = code;
		role.name = name;
		role.description = description;
		role.status = RoleStatus.ENABLED;
		role.sort = finalSort;
		role.createdAt = LocalDateTime.now();
		role.updatedAt = role.createdAt;
		return role;
	}

	/**
	 * 从持久化数据重建角色
	 */
	public static Role reconstitute(Long id, RoleCode code, RoleName name,
									String description, RoleStatus status, Integer sort,
									LocalDateTime createdAt, LocalDateTime updatedAt) {
		Role role = new Role();
		role.id = id;
		role.code = code;
		role.name = name;
		role.description = description;
		role.status = status;
		role.sort = sort;
		role.createdAt = createdAt;
		role.updatedAt = updatedAt;
		return role;
	}

	/**
	 * 更新角色展示信息（编码不可变更，系统内置角色允许更新展示信息）
	 */
	public void updateInfo(RoleName name, String description, Integer sort) {
		if (name != null) {
			this.name = name;
		}
		validateDescription(description);
		this.description = description;
		if (sort != null) {
			validateSort(sort);
			this.sort = sort;
		}
		this.updatedAt = LocalDateTime.now();
	}

	/**
	 * 启用角色
	 */
	public void enable() {
		ClientAssert.isTrue(this.status == RoleStatus.DISABLED, "ROLE-011", "角色已处于启用状态");
		this.status = RoleStatus.ENABLED;
		this.updatedAt = LocalDateTime.now();
	}

	/**
	 * 禁用角色（系统内置保护角色禁止禁用）
	 */
	public void disable() {
		ClientAssert.isTrue(!isSystemReserved(), "ROLE-013", "系统内置角色禁止禁用");
		ClientAssert.isTrue(this.status == RoleStatus.ENABLED, "ROLE-012", "角色已处于禁用状态");
		this.status = RoleStatus.DISABLED;
		this.updatedAt = LocalDateTime.now();
	}

	/**
	 * 校验角色是否可被安全删除（非系统内置 + 必须已禁用）
	 */
	public void assertDeletable() {
		ClientAssert.isTrue(!isSystemReserved(), "ROLE-014", "系统内置角色禁止删除");
		ClientAssert.isTrue(this.status == RoleStatus.DISABLED, "ROLE-015", "启用状态的角色必须先禁用后才允许删除");
	}

	/**
	 * 校验角色是否处于可授权状态（仅启用态允许分配权限/菜单）
	 */
	public void assertAssignable() {
		ClientAssert.isTrue(this.status == RoleStatus.ENABLED, "ROLE-017", "禁用状态的角色禁止分配权限或菜单");
	}

	/**
	 * 校验是否允许清空全部权限（系统内置角色禁止清空）
	 */
	public void assertCanClearPermissions() {
		ClientAssert.isTrue(!isSystemReserved(), "ROLE-018", "系统内置角色禁止清空全部权限");
	}

	/**
	 * 是否为系统内置保护角色
	 */
	public boolean isSystemReserved() {
		return this.code != null && this.code.isSystemReserved();
	}

	/**
	 * 是否启用
	 */
	public boolean isEnabled() {
		return this.status == RoleStatus.ENABLED;
	}

	private static void validateDescription(String description) {
		if (description != null) {
			ClientAssert.isTrue(description.length() <= MAX_DESC_LENGTH,
				"ROLE-005", "角色描述长度不能超过200个字符");
		}
	}

	private static void validateSort(int sort) {
		ClientAssert.isTrue(sort >= 0, "ROLE-006", "排序号不能为负数");
	}
}
