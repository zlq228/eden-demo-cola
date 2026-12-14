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

package org.ylzl.eden.demo.domain.role.gateway;

import org.ylzl.eden.demo.domain.role.entity.Role;

import java.util.List;

/**
 * 角色领域防腐层（E1 实战挖空骨架：仅保留跨聚合 RbacDomainService 依赖的 4 个方法签名）
 *
 * @author <a href="mailto:shiyindaxiaojie@gmail.com">gyl</a>
 * @since 2.4.x
 */
public interface RoleGateway {

	/**
	 * 根据ID列表查询角色（跨聚合 RbacDomainService 依赖）
	 *
	 * @param ids 角色ID列表
	 * @return 角色列表
	 */
	List<Role> findByIds(List<Long> ids);

	/**
	 * 检查角色是否被用户使用（跨聚合 RbacDomainService 依赖）
	 *
	 * @param roleId 角色ID
	 * @return 是否被使用
	 */
	boolean isUsedByUser(Long roleId);

	/**
	 * 查询角色的权限ID列表（跨聚合 RbacDomainService 依赖）
	 *
	 * @param roleId 角色ID
	 * @return 权限ID列表
	 */
	List<Long> findPermissionIdsByRoleId(Long roleId);

	/**
	 * 查询角色的菜单ID列表（跨聚合 RbacDomainService 依赖）
	 *
	 * @param roleId 角色ID
	 * @return 菜单ID列表
	 */
	List<Long> findMenuIdsByRoleId(Long roleId);

	/**
	 * 保存角色
	 * @param role
	 */
	void save(Role role);

	// TODO(E1): 请在 RFC 中自行抽象角色保存（注意新增回填ID/克隆需要）、单条查询、编码判重、删除及权限/菜单关联写入等仓储方法
}
