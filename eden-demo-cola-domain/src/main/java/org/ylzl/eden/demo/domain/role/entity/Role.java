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

import java.time.LocalDateTime;

/**
 * 角色聚合根（E1 实战挖空骨架：仅保留跨聚合编译依赖的最小字段与方法签名）
 *
 * @author <a href="mailto:shiyindaxiaojie@gmail.com">gyl</a>
 * @since 2.4.x
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Role {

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
	public static Role create(RoleCode code, RoleName name, String description, int sort) {
		Role role = new Role();
		role.code = code;
		role.name = name;
		role.description = description;
		role.status = RoleStatus.ENABLED;
		role.sort = sort;
		role.createdAt = LocalDateTime.now();
		role.updatedAt = role.createdAt;
		return role;
	}

	/**
	 * 从持久化数据重建角色（跨聚合单测依赖签名）
	 */
	public static Role reconstitute(Long id, RoleCode code, RoleName name,
									String description, RoleStatus status, Integer sort,
									LocalDateTime createdAt, LocalDateTime updatedAt) {
		throw new UnsupportedOperationException("TODO(E1): 请按 E1 PRD 实现角色聚合根重建与领域行为");
	}

	/**
	 * 是否启用（跨聚合 RbacDomainService 依赖签名）
	 */
	public boolean isEnabled() {
		throw new UnsupportedOperationException("TODO(E1): 请按 E1 PRD 实现角色启用状态判断");
	}
}
