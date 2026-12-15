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
